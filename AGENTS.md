# Quy ước dự án PawCare (dành cho agent)

## 1. Lệnh kiểm chứng (chạy sau mỗi bước)
- Backend: `cd pawcare-clinic/backend` rồi `./gradlew bootRun`. Phải khởi động không lỗi.
- Sức khoẻ: `GET http://localhost:8080/api/health` phải trả `"today":"2026-12-20"`.
- Frontend: `cd pawcare-clinic/frontend` rồi `npm run build` phải kết thúc không lỗi.
- Nạp lại dữ liệu mẫu: dừng backend, chạy `database/init.sql`, bật lại backend.

## 2. Kiến trúc
- Phân lớp Controller - Service - Repository - DTO, package gốc `com.pawcare`.
- Controller chỉ nhận request, gọi service, trả response; không chứa quy tắc nghiệp vụ.
- Mọi quy tắc nghiệp vụ nằm trong service. Repository chỉ chứa truy vấn.
- Request và response dùng lớp trong `dto/`; response gói dạng `{ "stay": ... }`.
- Frontend: mọi lời gọi API nằm trong `src/api/staysApi.js`.

## 3. Đặt tên và ngôn ngữ
- Tên tệp, lớp, biến, hàm, bảng, cột: tiếng Anh có nghĩa; bảng và cột dạng snake_case.
- Thông báo lỗi, chú thích, Javadoc, chữ trên giao diện: tiếng Việt. Không dùng emoji hoặc ký tự biểu tượng.

## 4. Lỗi
- Ném `ApiException(HttpStatus, thông điệp)`; `GlobalExceptionHandler` trả `{ "error": "..." }`.
- 400 dữ liệu sai; 404 không tìm thấy; 409 vi phạm trạng thái hoặc quy tắc. Dữ liệu người dùng nhập không được gây 500.

## 5. Ngày và tiền
- Ngày hiện tại chỉ lấy từ `StayService.getToday()`. Cấm dùng `LocalDate.now()`.
- Ngày từ client phải qua `parseStrictDate(...)`.
- Tiền là số nguyên VND, tính bằng số nguyên, không dùng `double` hoặc `float`.

## 6. Dữ liệu
- Không sửa `database/init.sql`, `.env`, `PAWCARE_TODAY`. Bảng mới do JPA tự tạo từ entity.
- Huỷ đơn không xoá dòng, chỉ đổi `status`.

## 7. Phạm vi và cấm
- Chỉ sửa tệp cần cho bước đang làm; sửa tối thiểu, không định dạng lại cả tệp, giữ kiểu xuống dòng.
- Không thêm thư viện. Không sửa `sample-agent.diff`. Không làm hỏng `GET/POST /api/stays` hiện có.
- Không commit `.env`, `backend/build/`, `backend/.gradle/`, `frontend/node_modules/`.

## 8. Cách làm việc của agent
- Làm từng bước nhỏ theo `docs/PLAN.md`; trước khi sửa, nêu danh sách tệp sẽ đổi.
- Sau mỗi bước phải chạy thật và báo lệnh cùng kết quả thật (ca thành công và ca lỗi). Không báo "đạt" nếu chưa chạy.
- Không tự chạy `git commit`.