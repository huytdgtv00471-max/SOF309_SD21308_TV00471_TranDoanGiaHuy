package com.poly.sof309.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object cho chức năng cấp tài khoản mới trong trang quản lý tài khoản.
 * Website hiện không có đăng ký công khai; chức năng này nằm trong modal
 * "Cấp Tài Khoản Mới" của Ban Quản Lý.
 */
public class RegisterPage {
    private final WebDriverWait wait;

    private final By createAccountModal = By.id("createAccountModal");
    private final By createAccountForm = By.id("createAccountForm");
    private final By usernameInput = By.id("newTenDangNhap");
    private final By passwordInput = By.id("newMatKhau");
    private final By roleSelect = By.id("newVaiTro");
    private final By fullNameInput = By.id("newHoTen");
    private final By phoneInput = By.id("newSoDienThoai");
    private final By emailInput = By.id("newEmail");
    private final By submitButton = By.cssSelector("#createAccountForm button[type='submit']");

    public RegisterPage(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public boolean isFormDisplayed() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(createAccountForm)).isDisplayed();
    }

    public void enterUsername(String username) {
        var element = wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput));
        element.clear();
        element.sendKeys(username);
    }

    public void enterPassword(String password) {
        var element = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordInput));
        element.clear();
        element.sendKeys(password);
    }

    public void selectRole(String roleCode) {
        new org.openqa.selenium.support.ui.Select(
                wait.until(ExpectedConditions.elementToBeClickable(roleSelect)))
                .selectByValue(roleCode);
    }

    public void enterFullName(String fullName) {
        var element = wait.until(ExpectedConditions.visibilityOfElementLocated(fullNameInput));
        element.clear();
        element.sendKeys(fullName);
    }

    public void enterPhone(String phone) {
        var element = wait.until(ExpectedConditions.visibilityOfElementLocated(phoneInput));
        element.clear();
        element.sendKeys(phone);
    }

    public void enterEmail(String email) {
        var element = wait.until(ExpectedConditions.visibilityOfElementLocated(emailInput));
        element.clear();
        element.sendKeys(email);
    }

    public void submit() {
        wait.until(ExpectedConditions.elementToBeClickable(submitButton)).click();
    }
}
