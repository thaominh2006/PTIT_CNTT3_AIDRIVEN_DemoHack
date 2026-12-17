# PHIẾU NỘP BÀI – HACKATHON 01

- **Mã đề:** 01
- **Họ và tên:** Đỗ Thảo Minh
- **Lớp:** [Điền lớp]
- **Link repository:** https://github.com/thaominh2006/PTIT_CNTT3_AIDRIVEN_DemoHack
- **Hệ điều hành:** Windows
- **Java / Node.js:** [Điền phiên bản thực tế]

## 1. Tài liệu chuẩn bị trước khi giao việc (4.5)
- `AGENTS.md`: quy ước dự án và cách kiểm chứng.
- `docs/SPEC.md`: đặc tả 4.1–4.3, trường hợp biên và phạm vi không làm.
- `docs/PLAN.md`: kế hoạch theo bước và cách kiểm tra.

## 2. Bằng chứng chạy thật – 4.1
**Chưa ghi kết quả giả.** Sau khi chạy backend, thực hiện các lệnh dưới đây và dán nguyên output thực tế:

```powershell
curl.exe "http://localhost:8080/api/stays?petName=%20milo%20"
curl.exe "http://localhost:8080/api/stays?petName=milo&status=BOOKED"
curl.exe -i "http://localhost:8080/api/stays?status=UNKNOWN"
curl.exe -X POST -i "http://localhost:8080/api/stays/1/cancel"
curl.exe -X POST -i "http://localhost:8080/api/stays/4/cancel"
curl.exe -X POST -i "http://localhost:8080/api/stays/9999/cancel"
```

## 3. Bằng chứng chạy thật – 4.2
**Chưa ghi kết quả giả.** Cần tạo/đặt lại dữ liệu mẫu trước mỗi ca nếu dữ liệu đã thay đổi. Kiểm tra:
- Phí 0: đơn có ngày cũ cách TODAY ít nhất 3 ngày.
- Phí 15%: đơn có ngày cũ cách TODAY 1 hoặc 2 ngày.
- Phí 30%: đơn có ngày cũ đúng TODAY.
- Đổi quá 2 lần: lần thứ 3 trả 409.
- Ngày mới đủ 4 đơn BOOKED cùng loại: trả 409.
- Ngày mới sai định dạng/ngày không tồn tại: trả 400.
- Ngày nhận cũ đã qua: trả 409.
- GET `/api/stays/{id}/history` và tải lại trang để xác nhận lịch sử còn trong MySQL.

Ví dụ lệnh:
```powershell
curl.exe -X PUT "http://localhost:8080/api/stays/1/reschedule" -H "Content-Type: application/json" -d "{\"newDate\":\"2026-12-29\"}"
curl.exe "http://localhost:8080/api/stays/1/history"
```

## 4. Bằng chứng chạy thật – 4.3
**Chưa ghi kết quả giả.** Cần kiểm tra:
- PAW10 với đơn từ 2 đêm; PAW10 giảm tối đa 100.000.
- Không nhập mã: discount = 0.
- Mã khác PAW10 hoặc PAW10 với đơn 1 đêm: 400.
- Đơn chưa đến ngày nhận: 409.
- Đơn COMPLETED không thể đổi lịch/huỷ: 409.
- Báo cáo ngày hợp lệ và thiếu ngày: 400.

Ví dụ:
```powershell
curl.exe -X POST "http://localhost:8080/api/stays/3/complete" -H "Content-Type: application/json" -d "{\"loyaltyCode\":\"PAW10\"}"
curl.exe "http://localhost:8080/api/reports/daily?date=2026-12-20"
curl.exe -i "http://localhost:8080/api/reports/daily"
```

## 5. Phản biện mã agent – 4.4

| STT | Đoạn mã lỗi trong `sample-agent.diff` | Hậu quả khi chạy thật | Cách sửa đúng |
|---|---|---|---|
| 1 | Trong `cancelStay`, agent xoá điều kiện `if (stay.getStatus() != BOOKED)` và luôn đặt CANCELLED. | Đơn COMPLETED như ID 5 (Max) có thể bị đổi ngược thành CANCELLED; đơn CANCELLED cũng được huỷ lại, trái quy tắc 409. | Kiểm tra status phải là BOOKED; nếu không thì ném ApiException 409. |
| 2 | `daysBefore = ChronoUnit.DAYS.between(stay.getCheckInDate(), newDate)` | Tính khoảng cách giữa ngày cũ và ngày mới, không phải số ngày báo trước từ TODAY đến ngày nhận cũ. Ví dụ đơn ID 1 nhận 25/12/2026, TODAY 20/12/2026, dù đổi sang 26/12 thì code cho ra 1 ngày thay vì 5 ngày và tính sai phí. | Tính `ChronoUnit.DAYS.between(getToday(), oldDate)`. |
| 3 | `countByCheckInDateAndStatus(newDate, BOOKED)` không lọc `kennelType`. | Đơn SMALL có thể bị từ chối vì 4 đơn LARGE cùng ngày, dù sức chứa phải đếm riêng theo loại chuồng. | Dùng `countByCheckInDateAndKennelTypeAndStatus(newDate, stay.getKennelType(), BOOKED)`. |

## 6. Git, phạm vi sửa và build – 4.5
Sau khi thay thế code và kiểm tra trên máy cá nhân, dán kết quả thật:

```powershell
git log --oneline
git diff --stat <commit-starter-kit> HEAD
git status
cd pawcare-clinic/frontend
npm run build
```

Không đưa `.env`, `backend/build/`, `backend/.gradle/`, `frontend/node_modules/` lên GitHub. Không dùng nội dung dự kiến ở trên thay cho output thực tế.
