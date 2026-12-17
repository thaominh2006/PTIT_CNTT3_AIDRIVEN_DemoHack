# Đặc tả nghiệp vụ PawCare

## Phạm vi
Hoàn thành các mục 4.1, 4.2 và 4.3 trong đề Hackathon 01 trên backend, MySQL/JPA và React. Giữ nguyên luồng tạo đơn, danh sách và lọc trạng thái đã có.

## Quy ước chung
- TODAY lấy từ `PAWCARE_TODAY`, mặc định `2026-12-20`; không dùng ngày hệ điều hành.
- SMALL: 200.000 VND/đêm; LARGE: 250.000 VND/đêm.
- Sức chứa tối đa 4 đơn BOOKED cho mỗi ngày nhận và từng loại chuồng riêng biệt.
- Tiền VND là số nguyên.
- Lỗi trả `{ "error": "..." }`: 400 dữ liệu sai, 404 không tìm thấy, 409 sai trạng thái/quy tắc.
- Không sửa `database/init.sql`, `.env` hoặc `sample-agent.diff`.

## 4.1. Lọc tên và huỷ đơn
- GET `/api/stays?petName=` lọc gần đúng, bỏ khoảng trắng hai đầu, không phân biệt hoa/thường.
- Có thể kết hợp `petName` và `status`.
- Status không hợp lệ trả 400, không để enum gây 500.
- POST `/api/stays/{id}/cancel`: chỉ BOOKED; CANCELLED/COMPLETED trả 409; ID không tồn tại trả 404.
- Huỷ chỉ đổi status thành CANCELLED; giữ nguyên dòng MySQL; trả đơn cập nhật.
- UI có ô lọc tên, lọc status và nút Huỷ chỉ bật với BOOKED.

## 4.2. Đổi lịch và lịch sử
- PUT `/api/stays/{id}/reschedule`, body `{ "newDate": "YYYY-MM-DD" }`.
- Chỉ BOOKED; sai trạng thái 409; không tồn tại 404.
- Ngày mới phải đúng định dạng và là ngày lịch hợp lệ; sai 400. Ngày mới không trước TODAY và phải khác ngày hiện tại.
- Tối đa 2 lần đổi; lần thứ 3 trả 409.
- Nếu ngày nhận chuồng cũ đã qua TODAY thì trả 409.
- Sức chứa ngày mới đếm BOOKED theo cả ngày và kennelType; đủ 4 trả 409.
- Số ngày báo trước = số ngày từ TODAY đến ngày nhận chuồng cũ.
  - >= 3 ngày: phí 0.
  - 1–2 ngày: 15% totalPrice, làm tròn đến đồng.
  - 0 ngày: 30% totalPrice, làm tròn đến đồng.
  - < 0: không cho đổi, 409.
- Thành công: cập nhật checkInDate, tăng rescheduleCount, cộng totalFee; lưu oldDate, newDate, daysNotice, fee, createdAt vào `reschedule_logs`.
- Response gồm `stay`, `fee`, `history`.
- GET `/api/stays/{id}/history` trả lịch sử đã lưu.
- UI có nút Đổi ngày và xem lịch sử; tải lại trang vẫn còn lịch sử.

## 4.3. Hoàn tất và báo cáo
- POST `/api/stays/{id}/complete`, body có thể chứa `loyaltyCode`.
- Chỉ BOOKED và checkInDate <= TODAY; sai trạng thái hoặc chưa đến ngày trả 409; không tồn tại 404.
- Không nhập mã: discount = 0.
- PAW10 chỉ hợp lệ với đơn từ 2 đêm; giảm 10% totalPrice, làm tròn đến đồng, tối đa 100.000 VND.
- Mã khác hoặc PAW10 cho đơn 1 đêm trả 400.
- finalAmount = totalPrice + totalFee - discount.
- Lưu discount, finalAmount, status COMPLETED, completedDate = TODAY.
- GET `/api/reports/daily?date=YYYY-MM-DD`: thiếu/sai ngày trả 400.
- Báo cáo công suất BOOKED theo ngày D, tách SMALL/LARGE, số chỗ còn trống trên 4.
- Báo cáo doanh thu các đơn COMPLETED có completedDate = D: số đơn, tổng totalPrice, totalFee, discount, finalAmount.
- UI hiển thị báo cáo theo ngày.

## API được bổ sung
- `POST /api/stays/{id}/cancel`
- `PUT /api/stays/{id}/reschedule`
- `GET /api/stays/{id}/history`
- `POST /api/stays/{id}/complete`
- `GET /api/reports/daily?date=...`
