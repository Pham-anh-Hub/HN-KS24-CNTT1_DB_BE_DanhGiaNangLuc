# CINEMABOX

Họ tên: Phạm Phương Anh
Mã sinh viên: PTIT-HN-210
Lớp: HN-KS24-CNTT1

## Pha 2 (được dùng AI)

### Cách chống bán vượt số ghế khi nhiều người đặt cùng lúc

- **Cách đã chọn:** Sử dụng **khóa bi quan (`PESSIMISTIC_WRITE`)** ở tầng repository (`ShowtimeRepository.findByIdForUpdate` với `@Lock(LockModeType.PESSIMISTIC_WRITE)`) bên trong phương thức `@Transactional` của `BookingService.createBooking`.
- **Lý do chọn:** Khi nhiều request cùng đặt vào một suất chiếu, khóa dòng trên bảng `showtimes` buộc các giao dịch phải xếp hàng tuần tự, không bao giờ đọc trùng giá trị `available_seats` cũ để bán vượt ghế. So với hướng trừ ghế trước rồi hoàn lại nếu thanh toán lỗi, cách giữ khóa trong transaction tránh được việc một request sắp bị từ chối thanh toán (mất ~80 ms) tạm chiếm mất ghế và khiến request hợp lệ chạy song song bị trả `409 NOT_ENOUGH_SEATS` oan.
- **Cách kiểm chứng:** Chạy test đồng thời `BookingApiTest.datVeDongThoiNhieuThreadKhongBanVuotGheVaNhatQuan` (12 thread đồng thời gồm cả request hợp lệ và request vượt hạn mức 1.000.000 đồng) qua `.\gradlew.bat test`, xác nhận `available_seats >= 0`, `ghế ban đầu == ghế còn lại + tổng vé CONFIRMED`, và mọi vé `CONFIRMED` đều có `payment_ref`.

### Cách hoàn tác khi thanh toán lỗi

- `BookingService.createBooking` được bọc trong `@Transactional`. Sau khi khóa dòng `Showtime` và kiểm tra đủ ghế, hệ thống tính `totalAmount` rồi gọi `paymentGateway.charge(customerId, totalAmount)` trước khi cập nhật `available_seats` và lưu `Booking`.
- Khi `FakePaymentGateway` từ chối giao dịch (ném `PaymentFailedException` — một `RuntimeException`), Spring tự động **rollback toàn bộ transaction**, đồng thời `GlobalExceptionHandler` bắt `PaymentFailedException` và trả về HTTP `402 PAYMENT_FAILED` theo định dạng chung `ApiError`. Nhờ vậy số ghế trống của suất chiếu giữ nguyên và không có bản ghi `CONFIRMED` nào được lưu xuống CSDL.
- Đã kiểm chứng trực tiếp bằng test `BookingApiTest.thanhToanTuChoiTra402VaHoanTacDuLieu`.

### Test đã viết

1. **`vn.rikkei.cinemabox.CustomerApiErrorHandlingTest`** (7 test):
   - `bodyKhongPhaiJsonHopLeTra400DungDinhDang`: gửi JSON lỗi cú pháp vào `POST /api/customers`, kiểm tra trả `400 BAD_REQUEST` đúng cấu trúc `ApiError`.
   - `bodyRongTra400DungDinhDang`: gửi body rỗng vào `POST /api/customers`, kiểm tra trả `400 BAD_REQUEST`.
   - `contentTypeKhongPhaiJsonTra400DungDinhDang`: gửi `Content-Type: text/plain`, kiểm tra trả `400 BAD_REQUEST` thay vì `500`.
   - `validationFailTra400KemDetails`: gửi dữ liệu vi phạm `@NotNull`/`@Pattern`, kiểm tra trả `400 VALIDATION_FAILED` kèm danh sách `details`.
   - `saiKieuPathVariableTra400DungDinhDang`: gọi `GET /api/customers/abc`, kiểm tra trả `400 BAD_REQUEST`.
   - `saiKieuQueryParamTra400DungDinhDang`: gọi `GET /api/customers?page=abc`, kiểm tra trả `400 BAD_REQUEST`.
   - `phanTrangNgoaiPhamViTra400DungDinhDang`: gọi `GET /api/customers?page=-1&size=5`, kiểm tra trả `400 BAD_REQUEST`.

2. **`vn.rikkei.cinemabox.BookingApiTest`** (6 test):
   - `datVeThanhCongStandardVaGoldGiam15PhanTram`: kiểm tra đặt vé thành công (`201 Created`), có `paymentRef`, tính đúng giá cho khách `STANDARD` và giảm 15% làm tròn xuống tới đồng cho khách `GOLD`, trừ đúng `available_seats`.
   - `validationSaiTra400ValidationFailed`: gửi `quantity = 9`, kiểm tra trả `400 VALIDATION_FAILED` kèm `details` cho trường `quantity`.
   - `khachHoacSuatChieuKhongTonTaiTra404`: gửi `customerId` không tồn tại, kiểm tra trả `404 NOT_FOUND`.
   - `khongDuGheTra409VaKhongThayDoiDuLieu`: đặt vượt số ghế trống, kiểm tra trả `409 NOT_ENOUGH_SEATS` và `available_seats` giữ nguyên.
   - `thanhToanTuChoiTra402VaHoanTacDuLieu`: đặt tổng tiền > 1.000.000 đồng để kích hoạt `PaymentFailedException`, kiểm tra trả `402 PAYMENT_FAILED`, `available_seats` giữ nguyên và tổng số bản ghi `bookings` không tăng.
   - `datVeDongThoiNhieuThreadKhongBanVuotGheVaNhatQuan`: dùng `ExecutorService` + `CountDownLatch` bắn 12 request cùng lúc vào 1 suất chiếu (lẫn request hợp lệ và request vượt hạn mức), kiểm tra không bán vượt ghế, bảo toàn tổng ghế và mọi vé `CONFIRMED` đều có `paymentRef`.

### Nhật ký dùng AI

| # | Hỏi AI điều gì                                                                                                                                                                                             | AI gợi ý gì | Phần nào giữ / sửa / bỏ, vì sao                                                                                                                                                                                                                                                                    |
|---|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|---|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 1 | Rà soát thực trạng code và bổ sung xử lý cho mục **4.2.4 phần d)** — Lỗi đầu vào khác của API khách hàng (ví dụ body không phải JSON hợp lệ) cũng trả `400` đúng định dạng lỗi chung, không được trả `500` | Chỉ ra `GlobalExceptionHandler` đang thiếu handler nên các lỗi JSON sai định dạng, validation, sai kiểu tham số, phân trang đều rơi vào `handleOther` (`500`); gợi ý bổ sung `@ExceptionHandler` cho `HttpMessageNotReadableException`, `MethodArgumentNotValidException`, `MethodArgumentTypeMismatchException`, `HttpMediaTypeNotSupportedException`, `ResponseStatusException`, v.v. | **Giữ** các handler bổ sung để trả `400` theo chuẩn `ApiError`; **sửa** mã `error` của `MethodArgumentNotValidException` từ `BAD_REQUEST` sang `VALIDATION_FAILED` để khớp đặc tả API đặt vé. Đã kiểm chứng bằng 7 test trong `CustomerApiErrorHandlingTest` (pass 7/7).                           |
| 2 | Phân tích và triển khai `POST /api/bookings` xử lý giảm giá `GOLD`, lỗi `402`/`409` và đặt vé đồng thời                                                                                                    | So sánh giữa trừ ghế trước (atomic update + hoàn ghế) với khóa bi quan `PESSIMISTIC_WRITE` trong `@Transactional`, đề xuất dùng `PESSIMISTIC_WRITE` | **Giữ** phương án `PESSIMISTIC_WRITE` (`findByIdForUpdate`) vì tránh được trả `409` oan cho request hợp lệ khi có request `402` chạy song song. Đã kiểm chứng bằng `BookingApiTest` (6/6 test pass, gồm test rollback `402` và test 12 thread đồng thời).                                          |
| 3 | Chạy `.\gradlew.bat test` bị lỗi biên dịch `package lombok does not exist` ở `BookingService` và `BookingDetailResponse`                                                                                   | Xóa 2 dòng `import lombok...` dư thừa thay vì thêm Lombok vào `build.gradle` | **Giữ** cách xóa 2 dòng import dư thừa vì `build.gradle` cấm sửa phần `dependencies` và cả 2 class đều không dùng annotation Lombok. Đã kiểm chứng bằng chạy lại `.\gradlew.bat test` với JDK 21: toàn bộ 15/15 test (`BookingApiTest`, `CustomerApiErrorHandlingTest`, `TuKiemTraTest`) đều xanh. |
