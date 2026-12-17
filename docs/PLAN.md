# Kế hoạch triển khai và kiểm chứng

| Bước | Phạm vi | Tệp chính | Kiểm chứng bắt buộc |
|---|---|---|---|
| 1 | Lọc tên, validate status, huỷ đơn | StayController, StayService, StayRepository | lọc ` milo `; kết hợp status; UNKNOWN trả 400; huỷ BOOKED; huỷ lại 409; ID lạ 404 |
| 2 | Đổi lịch, phí và lịch sử | StayService, StayRepository, RescheduleLog, RescheduleLogRepository, DTO, controller | phí 0/15%/30%; quá 2 lần 409; ngày không hợp lệ 400; đầy chuồng 409; lịch sử còn sau tải lại |
| 3 | Hoàn tất và báo cáo | CompleteStayRequest, StayService, ReportController, StayController | PAW10; cap 100.000; không mã; mã sai; đơn 1 đêm; chưa đến ngày; báo cáo ngày; thiếu ngày 400 |
| 4 | Giao diện | App.jsx, staysApi.js, styles.css | thao tác đủ 4.1–4.3; refresh và tải lại trang; không có lỗi Console |
| 5 | Bàn giao | submission.md | ghi kết quả chạy thật, git log, diff --stat, git status và build |

## Nguyên tắc
- Không ghi PASS trước khi chạy lệnh/thao tác tương ứng.
- Không sửa init.sql, .env, sample-agent.diff.
- Không commit tự động.
