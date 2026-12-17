# PawCare Hackathon 01 – bản triển khai đầy đủ mục 4.1–4.3

## Nội dung
- Backend Spring Boot: lọc tên, huỷ đơn, đổi lịch và lưu lịch sử, hoàn tất đơn, báo cáo ngày.
- Frontend React: lọc, tạo đơn, huỷ, đổi lịch, xem lịch sử, hoàn tất và báo cáo.
- Tài liệu: `AGENTS.md`, `docs/SPEC.md`, `docs/PLAN.md`, `submission.md`.

## Cài đặt và chạy trên Windows
1. Giải nén thư mục này.
2. Mở `pawcare-clinic/.env.example`, tạo bản sao tên `.env` trong `pawcare-clinic/` và điền mật khẩu MySQL vào `DB_PASSWORD`. Không đưa `.env` lên GitHub.
3. Tạo/nạp CSDL theo đề (chỉ khi muốn khôi phục dữ liệu mẫu): từ thư mục `pawcare-clinic`, dừng backend rồi chạy:
   `Get-Content database/init.sql | mysql -u root -p`
4. Mở terminal tại `pawcare-clinic/backend`, chạy:
   `.\gradlew.bat bootRun`
5. Mở terminal khác tại `pawcare-clinic/frontend`, chạy:
   `npm install`
   `npm run dev`
6. Mở `http://localhost:5173`.

## Lưu ý
- `init.sql` không bị chỉnh sửa. Hibernate tự tạo bảng `reschedule_logs` theo entity.
- Nếu bạn đã có `.env` trong thư mục dự án cũ, giữ lại file đó; không thay bằng file trống.
- `submission.md` cố ý để trống các phần output kiểm thử và Git. Chỉ điền sau khi tự chạy trên máy; không được ghi kết quả chưa chạy.
- Bản này được tạo từ starter-kit.zip bạn đã tải lên. Không tự động đẩy code lên GitHub và không tạo commit.
