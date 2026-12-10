package com.poly.sof309.ui.utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/**
 * Tạo WebDriver Chrome cho toàn bộ test giao diện.
 * - Chạy local: mở cửa sổ Chrome thật để quan sát.
 * - Chạy trên CI (GitHub Actions, biến môi trường CI=true) hoặc -Dheadless=true: tự bật headless.
 *
 * Lưu ý: KHÔNG bật implicitlyWait. Dự án chỉ dùng WebDriverWait (explicit wait);
 * trộn hai loại chờ sẽ làm thời gian chờ khó đoán.
 */
public final class DriverFactory {

    private DriverFactory() {
    }

    public static WebDriver createChrome() {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getenv("CI")) || Boolean.getBoolean("headless");
        if (headless) {
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
        }
        // Đặc tả NFR-05: giao diện thiết kế cho độ rộng >= 1280px.
        options.addArguments("--window-size=1920,1080");

        // Selenium 4.6+ tự tải chromedriver phù hợp (Selenium Manager), không cần cài tay.
        WebDriver driver = new ChromeDriver(options);
        if (!headless) {
            driver.manage().window().maximize();
        }
        return driver;
    }
}
