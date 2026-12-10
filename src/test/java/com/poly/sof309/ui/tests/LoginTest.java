package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.LoginPage.Role;
import com.poly.sof309.ui.utils.DriverFactory;
import com.poly.sof309.ui.utils.TestConfig;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.openqa.selenium.WebDriver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * [Y4 - Tuần 3] Kịch bản Selenium cho chức năng đăng nhập (docs/TEST_CASES.md, mục AUTH).
 * Lớp test CHỈ gọi hàm của LoginPage và assert; không có locator ở đây (đúng mô hình POM).
 *
 * Yêu cầu: Tomcat đang chạy web ở BASE_URL và đã nạp dữ liệu mẫu QLCCNew2.sql.
 * Chạy: mvn test -Dui.tests.exclude=none -Dtest=LoginTest
 */
@DisplayName("UI - Đăng nhập (Selenium POM)")
public class LoginTest {

    private WebDriver driver;
    private LoginPage loginPage;

    @BeforeEach
    void setUp() {
        driver = DriverFactory.createChrome();
        loginPage = new LoginPage(driver).open();
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("TC-AUTH-03: Kế toán đăng nhập thành công → vào trang /ketoan/")
    void testLoginKeToanThanhCong() {
        loginPage.login(Role.KETOAN, TestConfig.USER_KETOAN, TestConfig.DEMO_PASSWORD);

        assertTrue(loginPage.isBannerSuccess(), "Banner phải ở chế độ thành công");
        assertTrue(loginPage.getBannerMessage().contains("Đăng nhập thành công"),
                "Banner phải báo 'Đăng nhập thành công!'");
        assertTrue(loginPage.waitForUrlContains("/ketoan/"),
                "Sau đăng nhập phải chuyển đến trang chủ Kế toán, URL hiện tại: " + loginPage.getCurrentUrl());
    }

    @Test
    @DisplayName("TC-AUTH-01: Cư dân đăng nhập thành công → vào trang /cudan/")
    void testLoginCuDanThanhCong() {
        loginPage.login(Role.CUDAN, TestConfig.USER_CUDAN, TestConfig.DEMO_PASSWORD);

        assertTrue(loginPage.waitForUrlContains("/cudan/"),
                "Sau đăng nhập phải chuyển đến trang chủ Cư dân, URL hiện tại: " + loginPage.getCurrentUrl());
    }

    /**
     * Gom các TC báo lỗi vào một test tham số hóa (kỹ thuật @ParameterizedTest của Tuần 2).
     * Chuỗi rỗng viết là '' vì trong @CsvSource ô trống không có dấu nháy sẽ thành null.
     */
    @ParameterizedTest(name = "[{index}] {0} | user=''{1}'' | pass=''{2}''")
    @DisplayName("Đăng nhập thất bại → hiện đúng thông báo lỗi và ở lại trang đăng nhập")
    @CsvSource({
            // TC-AUTH-08: để trống cả hai ô
            "CUDAN,'','','Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.'",
            // TC-AUTH-09: để trống mật khẩu
            "CUDAN,cudan.p101,'','Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.'",
            // TC-AUTH-10: tên đăng nhập không tồn tại
            "CUDAN,khongtontai,123456,'Tên đăng nhập không tồn tại.'",
            // TC-AUTH-11: sai mật khẩu
            "CUDAN,cudan.p101,saimatkhau,'Mật khẩu không chính xác.'",
            // TC-AUTH-13: chọn sai tab vai trò (tài khoản Cư dân nhưng chọn tab Kế toán)
            "KETOAN,cudan.p101,123456,'Tên đăng nhập hoặc mật khẩu không đúng!'"
    })
    void testLoginThatBai(Role role, String username, String password, String expectedMessage) {
        loginPage.login(role, username, password);

        assertEquals(expectedMessage, loginPage.getBannerMessage());
        assertFalse(loginPage.isBannerSuccess(), "Banner không được ở chế độ thành công");
        assertTrue(loginPage.getCurrentUrl().contains("/dang-nhap"),
                "Đăng nhập lỗi thì phải ở lại trang đăng nhập");
    }

    @Test
    @DisplayName("TC-AUTH-07: Nút 'Tự động điền mẫu' điền sẵn tài khoản demo của vai trò đang chọn")
    void testTuDongDienMau() {
        loginPage.selectRole(Role.KETOAN).clickFillDemo();

        assertEquals("ketoan.lan", loginPage.getUsernameValue());
        assertEquals("123456", loginPage.getPasswordValue());
    }

    @Test
    @DisplayName("TC-AUTH-15: Nút con mắt chuyển ô mật khẩu giữa dạng ẩn và dạng chữ")
    void testHienAnMatKhau() {
        loginPage.enterPassword("123456");
        assertEquals("password", loginPage.getPasswordFieldType());

        loginPage.toggleShowPassword();
        assertEquals("text", loginPage.getPasswordFieldType());

        loginPage.toggleShowPassword();
        assertEquals("password", loginPage.getPasswordFieldType());
    }

    @Test
    @DisplayName("TC-AUTH-16/17: Đăng xuất xong không vào lại được trang nội bộ")
    void testDangXuatVaBiChanTruyCap() {
        loginPage.login(Role.KETOAN, TestConfig.USER_KETOAN, TestConfig.DEMO_PASSWORD);
        assertTrue(loginPage.waitForUrlContains("/ketoan/"));

        loginPage.logout();
        assertTrue(loginPage.isLoginPageDisplayed(), "Đăng xuất phải quay về trang đăng nhập");

        // Mở thẳng một trang nội bộ khi đã hết session → AuthFilter đẩy về /dang-nhap
        loginPage.open("/ketoan/bieu-gia");
        assertTrue(loginPage.isLoginPageDisplayed(), "Chưa đăng nhập thì phải bị chuyển về trang đăng nhập");
    }
}
