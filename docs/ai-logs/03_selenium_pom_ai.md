# AI Log 03 - Selenium Page Object Model (Tuần 3)

## 1. Mục tiêu
Xây dựng cấu trúc Selenium Page Object Model (POM), tách locator và thao tác giao diện khỏi kịch bản kiểm thử; sử dụng `WebDriverWait` để chờ phần tử sẵn sàng.

## 2. Prompt đã sử dụng
"Đọc cấu trúc website quản lý chung cư Java Servlet/JSP. Hãy xây dựng Page Object Model cho màn hình đăng nhập, chức năng cấp tài khoản mới và quản lý tài khoản. Dùng Selenium 4, JUnit 5, WebDriverWait; không dùng Thread.sleep(). Locator phải dựa trên id và cấu trúc HTML thật trong JSP."

## 3. Các Page Object
- `LoginPage.java`: thao tác với `#username`, `#password`, `#btnSubmitLogin`, `#errorBanner` trong `dang-nhap.jsp`.
- `RegisterPage.java`: thao tác với modal `#createAccountModal` và form `#createAccountForm` trong trang quản lý tài khoản. Đây là chức năng cấp tài khoản nội bộ cho Ban Quản Lý, không phải đăng ký công khai.
- `CrudPage.java`: thao tác danh sách tài khoản, mở form tạo tài khoản, bật/tắt trạng thái và reset mật khẩu trong `quan-ly-tai-khoan.jsp`.

## 4. Kịch bản kiểm thử
`LoginPageTest.java` mở Chrome và kiểm tra các trường đăng nhập hiển thị. Mặc định URL là `http://localhost:8080/chungcu/dang-nhap`; có thể ghi đè bằng thuộc tính `-Dapp.login.url=...`.

## 5. Kỹ thuật đã áp dụng
- Selenium WebDriver 4.
- `WebDriverWait` và `ExpectedConditions`.
- Page Object Model: pages chứa locator/hành động; tests chứa kịch bản.
- Không sử dụng `Thread.sleep()`.

## 6. Lưu ý kiểm chứng
Test giao diện chỉ chạy khi ứng dụng đã được triển khai trên Tomcat và truy cập được bằng URL cấu hình. Chưa ghi nhận kết quả Pass/Fail ở thời điểm tạo tài liệu; cần chạy trên máy cá nhân và cập nhật kết quả thực tế sau khi kiểm thử.
