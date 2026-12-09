# Nhật ký AI: Viết Unit Test cho Controller (JUnit 5)

## 1. Ngữ cảnh & Mục tiêu
- Tuần 2, môn SOF309: viết Unit Test cho controller, dùng `@ParameterizedTest` + `@CsvSource` kiểm tra biên của form, `assertThrows()` kiểm tra ngoại lệ nghiệp vụ; lệnh `mvn test` phải đạt 100% Pass.
- Công cụ AI: **Claude** (Anthropic).
- Controller của project là các servlet trong package `servlet`, nên test được đặt tại `src/test/java/servlet/controllers/`.
- Áp dụng cho: đăng nhập mật khẩu (`LoginServlet`), xuất hóa đơn và nhắc phí (`KeToanHoaDonServlet`), đăng nhập thẻ NFC (`DangNhapTheServlet`). Ngoài ra có test phụ cho `SaoKeParser`, `NFCTheUtil`, `HoaDonDAO`.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> (Tóm tắt) "Dựa trên code project, viết Unit Test cho controller bằng JUnit 5: `@ParameterizedTest` + `@CsvSource` kiểm tra biên form, `assertThrows` cho ngoại lệ nghiệp vụ, chạy được bằng `mvn test` mà không cần kết nối SQL Server."

## 3. Kết quả do AI sinh ra (Raw Output)
Các file AI sinh (gốc, trước khi sinh viên chạy `mvn test`):

| File | Nội dung chính |
|---|---|
| `pom.xml` | Thay JUnit 4 bằng `junit-jupiter 5.10.2`, thêm `mockito-core 5.10.0`, khai báo Surefire 3.5.4 |
| `servlet/controllers/LoginServletTest.java` | Form đăng nhập rỗng (9 tổ hợp `@CsvSource`); điều hướng theo vai trò (21 tổ hợp); `assertThrows` cho `IOException` và `ServletException` |
| `servlet/controllers/KeToanHoaDonServletTest.java` | Biên Tháng/Năm cho `/xuat` và `/nhac-phi` (17 tổ hợp: null, rỗng, chữ, `1.5`, có khoảng trắng, tràn `int`) |
| `servlet/controllers/DangNhapTheServletTest.java` | Thiếu số thẻ/token (7 tổ hợp); token sai (4 thẻ); hủy session cũ |
| `util/SaoKeParserTest.java` | `assertThrows` file rỗng và thiếu cột; phân loại dòng; dấu `;`; BOM |
| `util/NFCTheUtilTest.java` | Sinh/kiểm tra token, đầu vào thiếu hoặc sai, dựng URL |
| `dao/HoaDonDAOTest.java` | Biên Tháng (1–12) và Năm (≥ 2000) của xuất hóa đơn hàng loạt |

Phân tích của AI trước khi viết test:
- DAO được tạo bằng `new` trong servlet nên không thay bằng mock được, vì vậy chỉ test các nhánh chạy **trước** khi gọi DAO.
- Servlet không ném exception nghiệp vụ tự định nghĩa (lỗi trả về bằng JSON hoặc `redirect?error=`), nên `assertThrows` áp dụng cho `IOException`, `ServletException` và `Exception` của `SaoKeParser`.
- Gọi servlet bằng hàm public `service(request, response)` để không cần cùng package với `doPost` (protected).

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
**Những điểm AI làm sai hoặc thiếu (đã phát hiện khi rà soát):**
- Ban đầu AI dùng ngày `31/02/2026` làm dòng sao kê sai. Bộ phân tích ngày ở chế độ SMART tự lùi về 28/02, nên dòng này vẫn hợp lệ. Đã đổi thành `32/12/2026` (ngày > 31 mới bị từ chối).
- AI **không chạy được** `mvn test` (không có Maven, không có mạng), nên mọi test mới chỉ được rà soát thủ công.
- Thư mục `src/test/java/com` và `docs/ai-logs/README.md` của template thầy chưa được AI biết khi viết lần đầu; AI chưa đối chiếu cấu trúc package yêu cầu.

**Code / Tài liệu hoàn thiện sau khi bạn sửa:**
- Kết quả `mvn test`: _(Sinh viên điền: `Tests run: …, Failures: …, Errors: …`)_
- Test nào lỗi và cách sửa: _(Sinh viên điền)_
- Chỉnh sửa khác của sinh viên: _(Sinh viên điền)_
