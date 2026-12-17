# Quy ước dự án PawCare

## 1. Lệnh kiểm chứng
- Backend: từ `pawcare-clinic/backend`, chạy `.\gradlew.bat bootRun` trên Windows.
- Health check: `GET http://localhost:8080/api/health` phải trả `today` lấy từ cấu hình `PAWCARE_TODAY`.
- Frontend: từ `pawcare-clinic/frontend`, chạy `npm run build`.
- Không ghi kết quả kiểm thử là đạt nếu chưa chạy lệnh hoặc thao tác tương ứng.

## 2. Kiến trúc
- Backend theo Controller - Service - Repository - DTO, package gốc `com.pawcare`.
- Controller nhận request và trả response; quy tắc nghiệp vụ nằm trong service.
- Repository chỉ truy vấn dữ liệu.
- Frontend đặt toàn bộ lời gọi HTTP trong `src/api/staysApi.js`.

## 3. Quy ước
- Tên file, class, biến, hàm, bảng và cột dùng tiếng Anh có nghĩa; bảng/cột mới dùng snake_case.
- Thông báo lỗi và giao diện dùng tiếng Việt.
- Không dùng emoji hoặc icon trong giao diện.
- Tiền là số nguyên VND; không dùng `float` hoặc `double`.
- Ngày hiện tại lấy từ `StayService.getToday()`; không gọi `LocalDate.now()`.

## 4. Lỗi
- Ném `ApiException(HttpStatus, message)`.
- Response lỗi có dạng `{ "error": "..." }`.
- 400: dữ liệu đầu vào sai; 404: không tìm thấy; 409: sai trạng thái hoặc vi phạm quy tắc.

## 5. Dữ liệu và phạm vi
- Không sửa `database/init.sql`, `.env`, `PAWCARE_TODAY` hoặc `sample-agent.diff`.
- JPA tự tạo bảng lịch sử từ entity mới.
- Huỷ đơn chỉ đổi status thành CANCELLED, không xoá bản ghi.
- Không thêm thư viện.
- Không commit `.env`, `backend/build/`, `backend/.gradle/`, `frontend/node_modules/`.

## 6. Quy trình
- Làm theo `docs/PLAN.md`, thay đổi theo từng nhóm chức năng.
- Sau mỗi nhóm phải kiểm tra ca thành công và ca lỗi bằng cách chạy thật.
- Không tự tạo commit.
