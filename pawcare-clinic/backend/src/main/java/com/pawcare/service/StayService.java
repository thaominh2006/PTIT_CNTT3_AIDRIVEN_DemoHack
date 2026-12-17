package com.pawcare.service;

import com.pawcare.dto.CompleteStayRequest;
import com.pawcare.dto.CreateStayRequest;
import com.pawcare.exception.ApiException;
import com.pawcare.model.KennelType;
import com.pawcare.model.RescheduleLog;
import com.pawcare.model.Stay;
import com.pawcare.model.StayStatus;
import com.pawcare.repository.RescheduleLogRepository;
import com.pawcare.repository.StayRepository;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StayService {
  public static final int MAX_CAPACITY_PER_TYPE = 4;
  private static final int MAX_RESCHEDULE_COUNT = 2;

  private final StayRepository stayRepository;
  private final RescheduleLogRepository rescheduleLogRepository;
  private final String configuredToday;

  public StayService(StayRepository stayRepository, RescheduleLogRepository rescheduleLogRepository,
      @Value("${pawcare.today:2026-12-20}") String configuredToday) {
    this.stayRepository = stayRepository;
    this.rescheduleLogRepository = rescheduleLogRepository;
    this.configuredToday = configuredToday;
  }

  public LocalDate getToday() {
    return LocalDate.parse(configuredToday);
  }

  public LocalDate parseStrictDate(String rawDate, String fieldName) {
    if (rawDate == null || !rawDate.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " phải có định dạng YYYY-MM-DD");
    }
    try {
      return LocalDate.parse(rawDate);
    } catch (DateTimeParseException ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, fieldName + " không phải ngày hợp lệ");
    }
  }

  private Stay findStayOrThrow(Long stayId) {
    return stayRepository.findById(stayId)
        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn lưu trú"));
  }

  public List<Stay> listStays(String statusFilter, String petName) {
    List<Stay> stays = stayRepository.findAllByOrderByIdAsc();
    if (statusFilter != null && !statusFilter.isBlank()) {
      StayStatus targetStatus;
      try {
        targetStatus = StayStatus.valueOf(statusFilter.trim().toUpperCase());
      } catch (IllegalArgumentException ex) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Trạng thái lọc không hợp lệ");
      }
      stays = stays.stream().filter(stay -> stay.getStatus() == targetStatus).toList();
    }
    if (petName != null && !petName.trim().isEmpty()) {
      String keyword = petName.trim().toLowerCase();
      stays = stays.stream()
          .filter(stay -> stay.getPetName() != null && stay.getPetName().toLowerCase().contains(keyword))
          .toList();
    }
    return stays;
  }

  public Stay createStay(CreateStayRequest request) {
    if (request == null || request.getPetName() == null || request.getPetName().isBlank()
        || request.getOwnerName() == null || request.getOwnerName().isBlank()) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng nhập tên thú cưng và tên chủ nuôi");
    }
    KennelType kennelType;
    try {
      kennelType = KennelType.valueOf(request.getKennelType());
    } catch (Exception ex) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Loại chuồng phải là SMALL hoặc LARGE");
    }
    LocalDate checkInDate = parseStrictDate(request.getCheckInDate(), "checkInDate");
    if (checkInDate.isBefore(getToday())) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Không thể đặt lịch trong quá khứ");
    }
    if (request.getNights() == null || request.getNights() < 1 || request.getNights() > 30) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Số đêm phải từ 1 đến 30");
    }
    long used = stayRepository.countByCheckInDateAndKennelTypeAndStatus(checkInDate, kennelType, StayStatus.BOOKED);
    if (used >= MAX_CAPACITY_PER_TYPE) {
      throw new ApiException(HttpStatus.CONFLICT, "Loại chuồng này đã đủ sức chứa trong ngày đã chọn");
    }
    Stay stay = new Stay();
    stay.setPetName(request.getPetName().trim());
    stay.setOwnerName(request.getOwnerName().trim());
    stay.setKennelType(kennelType);
    stay.setCheckInDate(checkInDate);
    stay.setNights(request.getNights());
    stay.setTotalPrice(kennelType.getPricePerNight() * request.getNights());
    stay.setStatus(StayStatus.BOOKED);
    return stayRepository.save(stay);
  }

  @Transactional
  public Stay cancelStay(Long stayId) {
    Stay stay = findStayOrThrow(stayId);
    if (stay.getStatus() != StayStatus.BOOKED) {
      throw new ApiException(HttpStatus.CONFLICT, "Chỉ được huỷ đơn đang ở trạng thái BOOKED");
    }
    stay.setStatus(StayStatus.CANCELLED);
    return stayRepository.save(stay);
  }

  @Transactional
  public Map<String, Object> rescheduleStay(Long stayId, String rawNewDate) {
    Stay stay = findStayOrThrow(stayId);
    if (stay.getStatus() != StayStatus.BOOKED) {
      throw new ApiException(HttpStatus.CONFLICT, "Chỉ được đổi lịch đơn BOOKED");
    }
    if (stay.getRescheduleCount() >= MAX_RESCHEDULE_COUNT) {
      throw new ApiException(HttpStatus.CONFLICT, "Đơn đã đạt giới hạn đổi lịch 2 lần");
    }
    LocalDate newDate = parseStrictDate(rawNewDate, "newDate");
    LocalDate today = getToday();
    if (newDate.isBefore(today)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Ngày mới không được trước ngày hiện tại của hệ thống");
    }
    LocalDate oldDate = stay.getCheckInDate();
    if (newDate.equals(oldDate)) {
      throw new ApiException(HttpStatus.BAD_REQUEST, "Ngày mới phải khác ngày nhận chuồng hiện tại");
    }
    long daysNotice = ChronoUnit.DAYS.between(today, oldDate);
    if (daysNotice < 0) {
      throw new ApiException(HttpStatus.CONFLICT, "Không thể đổi lịch khi ngày nhận chuồng đã qua");
    }
    long used = stayRepository.countByCheckInDateAndKennelTypeAndStatus(newDate, stay.getKennelType(), StayStatus.BOOKED);
    if (used >= MAX_CAPACITY_PER_TYPE) {
      throw new ApiException(HttpStatus.CONFLICT, "Loại chuồng này đã đủ sức chứa trong ngày mới");
    }
    int fee = calculateRescheduleFee(stay.getTotalPrice(), daysNotice);
    stay.setCheckInDate(newDate);
    stay.setRescheduleCount(stay.getRescheduleCount() + 1);
    stay.setTotalFee(stay.getTotalFee() + fee);
    Stay saved = stayRepository.save(stay);

    RescheduleLog log = new RescheduleLog();
    log.setStayId(stayId);
    log.setOldDate(oldDate);
    log.setNewDate(newDate);
    log.setDaysNotice((int) daysNotice);
    log.setFee(fee);
    log.setCreatedAt(today);
    rescheduleLogRepository.save(log);

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("stay", saved);
    result.put("fee", fee);
    result.put("history", rescheduleLogRepository.findByStayIdOrderByIdAsc(stayId));
    return result;
  }

  private int calculateRescheduleFee(int totalPrice, long daysNotice) {
    if (daysNotice >= 3) return 0;
    if (daysNotice >= 1) return (int) ((totalPrice * 15L + 50L) / 100L);
    return (int) ((totalPrice * 30L + 50L) / 100L);
  }

  public List<RescheduleLog> getRescheduleHistory(Long stayId) {
    findStayOrThrow(stayId);
    return rescheduleLogRepository.findByStayIdOrderByIdAsc(stayId);
  }

  @Transactional
  public Stay completeStay(Long stayId, CompleteStayRequest request) {
    Stay stay = findStayOrThrow(stayId);
    if (stay.getStatus() != StayStatus.BOOKED) {
      throw new ApiException(HttpStatus.CONFLICT, "Chỉ được hoàn tất đơn BOOKED");
    }
    if (stay.getCheckInDate().isAfter(getToday())) {
      throw new ApiException(HttpStatus.CONFLICT, "Chưa đến ngày nhận chuồng, không thể hoàn tất đơn");
    }
    String code = request == null || request.getLoyaltyCode() == null
        ? "" : request.getLoyaltyCode().trim().toUpperCase();
    int discount = 0;
    if (!code.isEmpty()) {
      if (!"PAW10".equals(code) || stay.getNights() < 2) {
        throw new ApiException(HttpStatus.BAD_REQUEST, "Mã ưu đãi không hợp lệ cho đơn này");
      }
      discount = (int) Math.min(100000L, (stay.getTotalPrice() + 5L) / 10L);
    }
    stay.setDiscount(discount);
    stay.setFinalAmount(stay.getTotalPrice() + stay.getTotalFee() - discount);
    stay.setStatus(StayStatus.COMPLETED);
    stay.setCompletedDate(getToday());
    return stayRepository.save(stay);
  }

  public Map<String, Object> getDailyReport(String rawDate) {
    LocalDate date = parseStrictDate(rawDate, "date");
    long bookedSmall = stayRepository.countByCheckInDateAndKennelTypeAndStatus(date, KennelType.SMALL, StayStatus.BOOKED);
    long bookedLarge = stayRepository.countByCheckInDateAndKennelTypeAndStatus(date, KennelType.LARGE, StayStatus.BOOKED);
    List<Stay> completed = stayRepository.findByCompletedDateAndStatus(date, StayStatus.COMPLETED);
    long totalPrice = 0, totalFee = 0, totalDiscount = 0, finalAmount = 0;
    for (Stay stay : completed) {
      totalPrice += stay.getTotalPrice();
      totalFee += stay.getTotalFee();
      totalDiscount += stay.getDiscount();
      finalAmount += stay.getFinalAmount();
    }
    Map<String, Object> occupancy = new LinkedHashMap<>();
    occupancy.put("small", Map.of("booked", bookedSmall, "available", MAX_CAPACITY_PER_TYPE - bookedSmall));
    occupancy.put("large", Map.of("booked", bookedLarge, "available", MAX_CAPACITY_PER_TYPE - bookedLarge));
    Map<String, Object> revenue = new LinkedHashMap<>();
    revenue.put("completedCount", completed.size());
    revenue.put("totalPrice", totalPrice);
    revenue.put("totalFee", totalFee);
    revenue.put("discount", totalDiscount);
    revenue.put("finalAmount", finalAmount);
    Map<String, Object> report = new LinkedHashMap<>();
    report.put("date", date);
    report.put("occupancy", occupancy);
    report.put("revenue", revenue);
    return report;
  }
}
