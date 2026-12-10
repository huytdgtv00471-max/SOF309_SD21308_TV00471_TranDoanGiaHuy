package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm tra smoke UI cho trang đăng nhập.
 * Chạy khi ứng dụng Tomcat đang hoạt động.
 */
class LoginPageTest {
    private WebDriver driver;

    private String loginUrl() {
        return System.getProperty(
                "app.login.url",
                "http://localhost:8080/chungcu/dang-nhap"
        );
    }

    @BeforeEach
    void setUp() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        if (Boolean.parseBoolean(System.getenv("CI"))) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("Trang đăng nhập hiển thị ô tài khoản và mật khẩu")
    void loginPageShouldBeDisplayed() {
        LoginPage loginPage = new LoginPage(driver).open(loginUrl());
        assertTrue(loginPage.isDisplayed(),
                "Trang đăng nhập phải hiển thị ô tên đăng nhập và mật khẩu");
    }
}
