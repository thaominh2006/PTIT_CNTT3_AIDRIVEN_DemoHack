# Đặc tả chức năng PawCare - Hackathon 01

Nền: TODAY = 2026-12-20. Giá SMALL 200.000, LARGE 250.000 VND/đêm. Sức chứa tối đa 4 đơn BOOKED cho mỗi cặp (ngày nhận, loại chuồng); SMALL và LARGE đếm riêng. Lỗi trả `{ "error": "..." }`.

## 1. API
| Method | Đường dẫn | Đầu vào | Thành công |
|---|---|---|---|
| GET | /api/stays | query `status`, `petName` (tuỳ chọn) | 200 `{ stays }` theo id tăng |
| POST | /api/stays/{id}/cancel | không | 200 `{ stay }` |
| POST | /api/stays/{id}/reschedule | `{ newDate }` | 200 `{ stay, fee, history }` |
| GET | /api/stays/{id}/reschedules | không | 200 `{ history }` |
| POST | /api/stays/{id}/complete | `{ loyaltyCode }` (tuỳ chọn) | 200 `{ stay }` |
| GET | /api/reports/daily | query `date=YYYY-MM-DD` | 200 báo cáo |

## 2. Lọc và huỷ (4.1)
- `petName`: cắt khoảng trắng hai đầu, so khớp chứa chuỗi, không phân biệt hoa thường; rỗng hoặc toàn khoảng trắng thì không lọc. Dùng chung được với `status`.
- `status`: rỗng thì không lọc; khác BOOKED/CANCELLED/COMPLETED thì 400.
- Huỷ: không tồn tại 404; không phải BOOKED 409; còn lại đổi sang CANCELLED, giữ dòng dữ liệu.

## 3. Đổi ngày nhận chuồng (4.2)
Thứ tự kiểm tra: (1) đơn tồn tại, 404; (2) status BOOKED, 409; (3) newDate hợp lệ: đúng YYYY-MM-DD, ngày có thật, không trước TODAY, khác ngày nhận hiện tại, sai thì 400; (4) rescheduleCount < 2, 409; (5) daysBefore >= 0, 409; (6) ngày mới chưa đủ 4 đơn BOOKED cùng loại chuồng, 409.
- daysBefore = số ngày từ TODAY đến ngày nhận CŨ.
- Phí: daysBefore >= 3 thì 0; 1 hoặc 2 thì 15% totalPrice; 0 thì 30% totalPrice (số nguyên).
- Thành công: cập nhật checkInDate, rescheduleCount + 1, totalFee += phí; ghi một dòng vào bảng `reschedule_logs` (stay_id, old_date, new_date, days_before, fee, performed_date = TODAY).
- Phần tử history: id, stayId, oldDate, newDate, daysBefore, fee, performedDate; sắp theo id tăng.

## 4. Hoàn tất và báo cáo (4.3)
Thứ tự kiểm tra hoàn tất: 404; status BOOKED (409); checkInDate <= TODAY (409); loyaltyCode (400).
- loyaltyCode vắng/null/rỗng: discount 0. Đúng chữ `PAW10`: nights >= 2 thì giảm min(10% totalPrice, 100.000); nights = 1 thì 400. Giá trị khác: 400.
- finalAmount = totalPrice + totalFee - discount; completedDate = TODAY; status COMPLETED.
- Báo cáo ngày D (thiếu hoặc sai ngày: 400):
  - capacity: mỗi loại chuồng có `booked` (đơn BOOKED có checkInDate = D) và `available` = 4 - booked.
  - revenue: đơn COMPLETED có completedDate = D: `completedCount`, `totalPrice`, `totalFee`, `totalDiscount`, `totalFinalAmount`.

## 5. Trường hợp biên
- id trong đường dẫn không phải số: 400. Body thiếu hoặc JSON hỏng: 400.
- newDate null, rỗng, sai định dạng, hoặc "2026-02-31": 400.
- Đơn nhận đúng TODAY vẫn đổi được (phí 30%) nếu ngày mới còn chỗ.
- Sau COMPLETED: đổi lịch và huỷ đều 409.
- Báo cáo ngày không có dữ liệu: các số bằng 0, không lỗi.

## 6. Không làm
Đăng nhập/phân quyền, xoá cứng đơn, sửa số đêm hoặc loại chuồng, hoàn tiền khi huỷ, phân trang, mã ưu đãi khác PAW10, múi giờ, sửa init.sql, thêm thư viện.