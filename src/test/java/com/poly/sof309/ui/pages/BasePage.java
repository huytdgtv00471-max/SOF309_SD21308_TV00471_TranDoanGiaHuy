package com.poly.sof309.ui.pages;

import com.poly.sof309.ui.utils.TestConfig;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Lớp cha của mọi Page Object: giữ driver và các hàm chờ dùng chung.
 * Mọi thao tác tìm phần tử đều đi qua WebDriverWait, tuyệt đối không dùng Thread.sleep().
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, TestConfig.TIMEOUT);
    }

    // ---------- Điều hướng ----------

    /** Mở một đường dẫn tương đối so với BASE_URL, ví dụ open("/ketoan/bieu-gia"). */
    public void open(String path) {
        driver.get(TestConfig.BASE_URL + path);
    }

    /** Đăng xuất bằng đúng URL mà nút "Đăng xuất" ở sidebar đang trỏ tới (GET /logout). */
    public void logout() {
        open("/logout");
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /** Chờ đến khi URL chứa đoạn path mong muốn (ví dụ sau khi redirect). */
    public boolean waitForUrlContains(String fragment) {
        return wait.until(ExpectedConditions.urlContains(fragment));
    }

    // ---------- Tìm & chờ phần tử ----------

    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    // ---------- Hành động ----------

    protected void click(By locator) {
        waitClickable(locator).click();
    }

    protected void type(By locator, String text) {
        WebElement element = waitVisible(locator);
        element.clear();
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    protected String getText(By locator) {
        return waitVisible(locator).getText().trim();
    }

    /**
     * Gán giá trị bằng JavaScript. Chỉ dùng cho ô {@code <input type="date">}:
     * sendKeys vào ô date phụ thuộc ngôn ngữ/định dạng của Chrome nên không ổn định.
     */
    protected void setValueByJs(By locator, String value) {
        WebElement element = waitVisible(locator);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));",
                element, value);
    }

    /** Chấp nhận hộp thoại confirm() của trình duyệt (ví dụ "Bạn có chắc chắn muốn xóa?"). */
    protected void acceptConfirmDialog() {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.accept();
    }
}
