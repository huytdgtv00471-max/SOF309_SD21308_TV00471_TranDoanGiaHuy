package com.poly.sof309.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object cho màn hình đăng nhập của hệ thống quản lý chung cư.
 * Locator được đối chiếu với WEB-INF/views/dang-nhap.jsp.
 */
public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By submitButton = By.id("btnSubmitLogin");
    private final By errorBanner = By.id("errorBanner");
    private final By passwordForm = By.id("passwordForm");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public LoginPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(passwordForm));
        return this;
    }

    public boolean isDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput)).isDisplayed()
                && driver.findElement(passwordInput).isDisplayed();
    }

    public void enterUsername(String username) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(usernameInput));
        element.clear();
        element.sendKeys(username);
    }

    public void enterPassword(String password) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput));
        element.clear();
        element.sendKeys(password);
    }

    public void submit() {
        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        submit();
    }

    public String getErrorMessage() {
        WebElement banner = wait.until(ExpectedConditions.visibilityOfElementLocated(errorBanner));
        return banner.getText().trim();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
