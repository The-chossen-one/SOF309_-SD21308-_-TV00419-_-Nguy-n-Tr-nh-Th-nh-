package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model (POM - Tuần 3) cho màn hình Đăng nhập Admin/POS (login_admin.jsp).
 * Quản lý tập trung toàn bộ Locator và tương tác DOM bằng WebDriverWait.
 */
public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Các Locator khớp với file src/main/webapp/views/auth/login_admin.jsp
    private final By txtUsername = By.name("username");
    private final By txtPassword = By.name("password");
    private final By btnLogin = By.xpath("//button[@type='submit']");
    private final By swalErrorText = By.cssSelector(".swal2-html-container");
    private final By swalConfirmBtn = By.cssSelector(".swal2-confirm");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/login");
    }

    public void enterUsername(String username) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(txtUsername));
        field.clear();
        if (username != null) {
            field.sendKeys(username);
        }
    }

    public void enterPassword(String password) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(txtPassword));
        field.clear();
        if (password != null) {
            field.sendKeys(password);
        }
    }

    public void clickLogin() {
        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(btnLogin));
        button.click();
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }

    public String getErrorMessage() {
        WebElement errorEl = wait.until(ExpectedConditions.visibilityOfElementLocated(swalErrorText));
        return errorEl.getText().trim();
    }

    public void closeAlertIfPresent() {
        if (!driver.findElements(swalConfirmBtn).isEmpty()) {
            wait.until(ExpectedConditions.elementToBeClickable(swalConfirmBtn)).click();
        }
    }
}
