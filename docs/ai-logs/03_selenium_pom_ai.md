# Nhật ký AI: Xây dựng khung Selenium Page Object Model (Tuần 3)

## 1. Ngữ cảnh & Mục tiêu
- Tuần 3, môn SOF309 (Y4 - phần 1): dựng khung tự động hóa giao diện bằng Selenium WebDriver theo mô hình **Page Object Model**; locator nằm ở `pages/`, kịch bản test nằm ở `tests/`; chờ phần tử bằng `WebDriverWait`, không dùng `Thread.sleep()`.
- Công cụ AI: **Claude** (Anthropic).
- Web của project (POLYBUILDING) **không có trang Đăng ký và không có "Sản phẩm"** như cẩm nang mẫu, nên đã quy đổi:
  - `LoginPage` → trang `/dang-nhap` (6 tab vai trò, form đăng nhập gửi bằng AJAX).
  - `RegisterPage` → bỏ (hệ thống không cho tự đăng ký, tài khoản do Ban quản lý cấp).
  - `ProductPage` → `BieuGiaPage`, màn hình CRUD "Quản lý biểu giá dịch vụ" của Kế toán (`/ketoan/bieu-gia`).

## 2. Câu lệnh đã gửi cho AI (Prompt)
> (Tóm tắt) "Đã làm xong tuần 1, 2. Dựa trên code project và cẩm nang `docs/HUONG_DAN_CHI_TIET_6_TUAN.md`, hãy làm tuần 3: xây Selenium POM cơ bản với các Page Class và test chạy được trên Chrome ở máy local."

## 3. Kết quả do AI sinh ra (Raw Output)
Các file AI sinh trong `src/test/java/com/poly/sof309/ui/`:

| File | Nội dung chính |
|---|---|
| `utils/TestConfig.java` | `BASE_URL` (mặc định `http://localhost:8080/chungcu`), timeout, tài khoản demo; đọc từ `-D...`, biến môi trường hoặc giá trị mặc định |
| `utils/DriverFactory.java` | Tạo ChromeDriver; tự bật headless khi `CI=true` hoặc `-Dheadless=true`; không dùng implicit wait |
| `pages/BasePage.java` | Lớp cha: `WebDriverWait`, `waitVisible`, `waitClickable`, `click`, `type`, nhận confirm() |
| `pages/LoginPage.java` | Locator theo `By.id`; enum 6 vai trò; `login(role, user, pass)`; đọc banner thành công/lỗi |
| `pages/BieuGiaPage.java` | Thêm / sửa đơn giá / xóa; nhận dòng theo cột ghi chú; chờ hiệu ứng modal Bootstrap kết thúc |
| `tests/LoginTest.java` | Đăng nhập Kế toán, Cư dân; `@ParameterizedTest` cho 5 trường hợp lỗi; tự điền mẫu; hiện/ẩn mật khẩu; đăng xuất và bị chặn truy cập |
| `tests/CrudTest.java` | Thêm → Sửa → Xóa biểu giá "Gửi xe máy" (ngày hiệu lực ở tương lai); thêm sai bậc để kiểm tra báo lỗi |

Đối chiếu với `docs/TEST_CASES.md`: TC-AUTH-01, 03, 07, 08, 09, 10, 11, 13, 15, 16, 17 và TC-KT-16, 17.

Điểm AI rút ra khi đọc code (ảnh hưởng đến cách viết test):
- Form đăng nhập gửi bằng `fetch` rồi hiện kết quả trong banner `#errorBanner.show`; đăng nhập thành công **chờ 1 giây mới chuyển trang** → phải chờ URL bằng `WebDriverWait`.
- Ô `<input type="date">` không gõ ổn định bằng `sendKeys` nên gán bằng JavaScript.
- Nút Xóa dùng `confirm()` của trình duyệt → dùng `alertIsPresent()` rồi `accept()`.
- Biểu giá điện/nước bị khóa sửa/xóa, bộ giá đang áp dụng không xóa được → test dùng dịch vụ gửi xe máy với ngày hiệu lực ở tương lai.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
**Những điểm AI làm sai hoặc thiếu (đã biết trước khi chạy):**
- AI **không chạy được** test: môi trường của AI không có Tomcat, SQL Server, Chrome và không tải được thư viện Maven, nên mới chỉ kiểm tra cú pháp Java và đối chiếu locator với file JSP.
- Cẩm nang mẫu nhắc `RegisterPage`/`ProductPage` nhưng web này không có; AI đã quy đổi như mục 1.
- Tài khoản Kế toán trong đặc tả có `ketoan.linh` và `ketoan.lan`; AI chọn `ketoan.lan` (khớp nút "Tự động điền mẫu"). Cần đối chiếu với dữ liệu thật trong DB.

**Code / Tài liệu hoàn thiện sau khi bạn sửa:**
- Kết quả chạy `mvn test -Dui.tests.exclude=none -Dtest="LoginTest,CrudTest"`: _(Sinh viên điền: `Tests run: …, Failures: …, Errors: …`)_
- Test nào lỗi và cách sửa: _(Sinh viên điền)_
- Chỉnh sửa khác của sinh viên: _(Sinh viên điền)_
