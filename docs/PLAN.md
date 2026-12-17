# Kế hoạch thực hiện

| Bước | Việc | Cách kiểm | Commit |
|---|---|---|---|
| 1 | 4.1 backend: lọc petName, status sai trả 400, huỷ đơn | curl: " milo ", UNKNOWN, huỷ 200/409/404; SELECT vẫn còn dòng | |
| 2 | 4.1 giao diện: ô tên, nút Huỷ | Thao tác trên trình duyệt, tải lại trang; npm run build | Có |
| 3 | 4.2 dữ liệu: entity RescheduleLog và repository | Khởi động lại backend, bảng reschedule_logs tự xuất hiện | |
| 4 | 4.2 service và endpoint đổi lịch, lịch sử | Ca phí 0/15/30, quá 2 lần, đủ chỗ, ngày sai, đã qua, sai trạng thái, 404 | |
| 5 | 4.2 giao diện: Đổi ngày, xem lịch sử | Đổi ngày, tải lại trang, lịch sử vẫn còn | Có |
| 6 | 4.3 backend: hoàn tất đơn | PAW10, trần 100.000, không mã, mã sai, chưa tới ngày, đổi/huỷ sau COMPLETED | |
| 7 | 4.3 backend: báo cáo theo ngày | Công suất và 4 số tiền khớp tính tay; thiếu ngày 400 | |
| 8 | 4.3 giao diện: nút Hoàn tất, báo cáo | Thao tác trình duyệt; npm run build | Có |
| 9 | Dọn: git diff --stat, git status, build, push | Không có .env, build, node_modules | Có |