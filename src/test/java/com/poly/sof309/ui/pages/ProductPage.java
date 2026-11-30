package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * Page Object Model (POM - Tuần 3) cho màn hình Quản lý Sản phẩm
 * (san_pham.jsp và sanpham-form.jsp).
 */
public class ProductPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    // Locator trên màn hình danh sách (san_pham.jsp)
    private final By btnCreateProduct = By.cssSelector("a[href*='action=create']");
    private final By txtSearch = By.id("productSearchInput");
    private final By tblProductBody = By.id("productTableBody");

    // Locator trên màn hình thêm/sửa sản phẩm (sanpham-form.jsp)
    private final By txtProductName = By.id("tenSp");
    private final By selCategory = By.id("maDm");
    private final By txtDisplayOrder = By.id("thuTuHienThi");
    private final By txtDescription = By.id("moTa");
    private final By btnSubmitForm = By.xpath("//form[@id='productForm']//button[@type='submit']");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openList(String baseUrl) {
        driver.get(baseUrl + "/admin/sanpham");
    }

    public void clickAddNewProduct() {
        wait.until(ExpectedConditions.elementToBeClickable(btnCreateProduct)).click();
    }

    public void searchProduct(String keyword) {
        WebElement searchBox = wait.until(ExpectedConditions.visibilityOfElementLocated(txtSearch));
        searchBox.clear();
        searchBox.sendKeys(keyword);
    }

    public boolean isProductVisibleInTable(String productName) {
        WebElement tbody = wait.until(ExpectedConditions.visibilityOfElementLocated(tblProductBody));
        return tbody.getText().contains(productName);
    }

    public void fillProductBasicInfo(String productName, String categoryId, String displayOrder, String description) {
        WebElement nameField = wait.until(ExpectedConditions.visibilityOfElementLocated(txtProductName));
        nameField.clear();
        nameField.sendKeys(productName);

        Select categorySelect = new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(selCategory)));
        if (categoryId != null && !categoryId.isEmpty()) {
            categorySelect.selectByValue(categoryId);
        }

        WebElement orderField = wait.until(ExpectedConditions.visibilityOfElementLocated(txtDisplayOrder));
        orderField.clear();
        orderField.sendKeys(displayOrder);

        WebElement descField = wait.until(ExpectedConditions.visibilityOfElementLocated(txtDescription));
        descField.clear();
        descField.sendKeys(description);
    }

    public void submitProductForm() {
        wait.until(ExpectedConditions.elementToBeClickable(btnSubmitForm)).click();
    }
}
