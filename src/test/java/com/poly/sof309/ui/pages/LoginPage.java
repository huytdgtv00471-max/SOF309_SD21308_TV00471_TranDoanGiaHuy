package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Page Object cho trang đăng nhập {@code /dang-nhap} (file dang-nhap.jsp).
 *
 * Đặc điểm của trang (quan trọng khi viết test):
 *  - Form gửi bằng AJAX (login.js → fetch POST /login), KHÔNG tải lại trang.
 *  - Kết quả (thành công lẫn lỗi) hiện trong banner #errorBanner, banner chỉ hiện khi có class "show".
 *  - Đăng nhập thành công: JS đợi ~1 giây rồi mới chuyển trang → phải dùng WebDriverWait chờ URL.
 *
 * Lớp này CHỈ chứa locator và hành động; mọi câu assert nằm ở lớp test.
 */
public class LoginPage extends BasePage {

    /** 6 tab vai trò trên trang đăng nhập, kèm id của phần tử tab. */
    public enum Role {
        CUDAN("roleCudan"),
        LETAN("roleLetan"),
        KYTHUAT("roleKythuat"),
        KETOAN("roleKetoan"),
        BAOVE("roleBaove"),
        BANQUANLY("roleBanquanly");

        private final String tabId;

        Role(String tabId) {
            this.tabId = tabId;
        }

        By locator() {
            return By.id(tabId);
        }
    }

    // ---------- Locator (ưu tiên By.id theo yêu cầu tuần 3) ----------
    private final By txtUsername = By.id("username");
    private final By txtPassword = By.id("password");
    private final By btnLogin = By.id("btnSubmitLogin");
    private final By btnFillDemo = By.id("btnFillDemo");
    private final By btnEyeToggle = By.id("eyeToggle");
    private final By lblFormTitle = By.id("formTitle");
    private final By bannerShown = By.cssSelector("#errorBanner.show");
    private final By bannerMessage = By.cssSelector("#errorBanner.show span");
    private final By bannerSuccess = By.cssSelector("#errorBanner.show.success-mode");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Hành động ----------

    public LoginPage open() {
        open("/dang-nhap");
        waitVisible(txtUsername);
        return this;
    }

    public LoginPage selectRole(Role role) {
        click(role.locator());
        // Tiêu đề form đổi sau ~150ms; chờ tab có class "active" để chắc chắn tab đã được chọn.
        wait.until(ExpectedConditions.attributeContains(role.locator(), "class", "active"));
        return this;
    }

    public LoginPage enterUsername(String username) {
        type(txtUsername, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        type(txtPassword, password);
        return this;
    }

    public LoginPage clickLogin() {
        click(btnLogin);
        return this;
    }

    /** Chọn tab vai trò → nhập tài khoản → bấm "Đăng nhập ngay". */
    public LoginPage login(Role role, String username, String password) {
        selectRole(role);
        enterUsername(username);
        enterPassword(password);
        return clickLogin();
    }

    public LoginPage clickFillDemo() {
        click(btnFillDemo);
        return this;
    }

    public LoginPage toggleShowPassword() {
        click(btnEyeToggle);
        return this;
    }

    // ---------- Đọc trạng thái ----------

    /** Chờ banner xuất hiện rồi trả về nội dung (cả thông báo lỗi lẫn thông báo thành công). */
    public String getBannerMessage() {
        waitVisible(bannerShown);
        return getText(bannerMessage);
    }

    public boolean isBannerSuccess() {
        waitVisible(bannerShown);
        return isPresent(bannerSuccess);
    }

    public String getUsernameValue() {
        return waitVisible(txtUsername).getAttribute("value");
    }

    public String getPasswordValue() {
        return waitVisible(txtPassword).getAttribute("value");
    }

    /** "password" (ẩn) hoặc "text" (hiện). */
    public String getPasswordFieldType() {
        return waitVisible(txtPassword).getAttribute("type");
    }

    public String getFormTitle() {
        return getText(lblFormTitle);
    }

    /** Chờ trang đăng nhập hiển thị lại (dùng sau khi đăng xuất hoặc bị chặn truy cập). */
    public boolean isLoginPageDisplayed() {
        waitForUrlContains("/dang-nhap");
        return waitVisible(txtUsername).isDisplayed();
    }
}
