package com.poly.sof309.ui.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page Object cho CRUD/quản lý tài khoản của Ban Quản Lý.
 * Các locator được lấy từ quan-ly-tai-khoan.jsp.
 */
public class CrudPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By createAccountButton =
            By.cssSelector("button[data-bs-target='#createAccountModal']");
    private final By accountTable = By.cssSelector("table.table");
    private final By accountRows = By.cssSelector("table.table tbody tr");
    private final By createAccountModal = By.id("createAccountModal");

    public CrudPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public CrudPage open(String url) {
        driver.get(url);
        wait.until(ExpectedConditions.visibilityOfElementLocated(accountTable));
        return this;
    }

    public int getAccountCount() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(accountTable));
        return driver.findElements(accountRows).size();
    }

    public void openCreateAccountForm() {
        wait.until(ExpectedConditions.elementToBeClickable(createAccountButton)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(createAccountModal));
    }

    public boolean isCreateAccountFormVisible() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(createAccountModal)).isDisplayed();
    }

    public void toggleAccount(String username, boolean active) {
        By toggle = By.id("switch_" + username);
        var checkbox = wait.until(ExpectedConditions.elementToBeClickable(toggle));
        if (checkbox.isSelected() != active) {
            checkbox.click();
        }
    }

    public void resetPassword(String username) {
        String safeUsername = username.replace("'", "\\'");
        By resetButton = By.xpath("//button[contains(@onclick, \"resetPassword('" + safeUsername + "')\")]");
        wait.until(ExpectedConditions.elementToBeClickable(resetButton)).click();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
