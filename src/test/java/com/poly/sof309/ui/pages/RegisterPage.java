package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model (POM - Tuần 3) cho màn hình Đăng ký Khách hàng (register.jsp).
 */
public class RegisterPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Các Locator khớp với file src/main/webapp/views/auth/register.jsp
    private final By txtFullName = By.id("tenKh");
    private final By txtPhone = By.id("soDienThoai");
    private final By txtEmail = By.id("email");
    private final By txtPassword = By.id("password");
    private final By txtConfirmPassword = By.id("confirmPassword");
    private final By chkAgreeTerms = By.id("dongYDieuKhoan");
    private final By btnRegister = By.xpath("//form[@id='registerForm']//button[@type='submit']");
    private final By swalMessage = By.cssSelector(".swal2-html-container");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/register");
    }

    public void fillRegistrationForm(String fullName, String phone, String email,
                                     String password, String confirmPassword, boolean agreeTerms) {
        typeText(txtFullName, fullName);
        typeText(txtPhone, phone);
        typeText(txtEmail, email);
        typeText(txtPassword, password);
        typeText(txtConfirmPassword, confirmPassword);

        WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(chkAgreeTerms));
        if (checkbox.isSelected() != agreeTerms) {
            checkbox.click();
        }
    }

    public void submitRegister() {
        wait.until(ExpectedConditions.elementToBeClickable(btnRegister)).click();
    }

    public void register(String fullName, String phone, String email,
                         String password, String confirmPassword, boolean agreeTerms) {
        fillRegistrationForm(fullName, phone, email, password, confirmPassword, agreeTerms);
        submitRegister();
    }

    public String getPopupMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(swalMessage)).getText().trim();
    }

    private void typeText(By locator, String text) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        if (text != null) {
            element.sendKeys(text);
        }
    }
}
