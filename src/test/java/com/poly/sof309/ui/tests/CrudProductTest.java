package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.ProductPage;
import com.poly.sof309.ui.utils.DriverManager;
import com.poly.sof309.ui.utils.TestListener;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.*;

/**
 * Kịch bản kiểm thử giao diện CRUD Sản phẩm bằng Selenium POM + TestNG (Tuần 3 & Tuần 4 - Y4).
 * Minh họa ràng buộc phụ thuộc dependsOnMethods giữa luồng xem danh sách và tìm kiếm sản phẩm.
 */
@Listeners(TestListener.class)
public class CrudProductTest {
    private static final String BASE_URL = System.getProperty("app.baseUrl", "http://localhost:8080");
    private WebDriver driver;
    private LoginPage loginPage;
    private ProductPage productPage;

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        if (!DriverManager.isServerReachable("localhost", 8080, 1500)) {
            throw new SkipException("Bỏ qua UI test vì máy chủ Web localhost:8080 chưa khởi động.");
        }
        driver = DriverManager.initDriver();
        loginPage = new LoginPage(driver);
        productPage = new ProductPage(driver);

        // Đăng nhập bằng tài khoản quản trị trước khi vào màn hình /admin/sanpham
        loginPage.open(BASE_URL);
        loginPage.login("admin", "123456");
    }

    @AfterClass(alwaysRun = true)
    public void tearDownClass() {
        DriverManager.quitDriver();
    }

    @Test(groups = {"smoke"}, description = "Hiển thị danh sách sản phẩm tại /admin/sanpham")
    public void testOpenProductListSuccess() {
        productPage.openList(BASE_URL);
        Assert.assertTrue(driver.getCurrentUrl().contains("/admin/sanpham"),
                "Phải truy cập thành công vào trang quản lý sản phẩm");
    }

    @Test(groups = {"regression"}, dependsOnMethods = {"testOpenProductListSuccess"},
            description = "Tìm kiếm sản phẩm trên bảng sau khi mở danh sách thành công")
    public void testSearchProductOnList() {
        productPage.searchProduct("Trà");
        Assert.assertTrue(driver.getCurrentUrl().contains("/admin/sanpham"),
                "Tìm kiếm nhanh phải hoạt động ngay trên trang danh sách sản phẩm");
    }

    @Test(groups = {"regression"}, dependsOnMethods = {"testOpenProductListSuccess"},
            description = "Mở form thêm mới sản phẩm từ nút THÊM SẢN PHẨM MỚI")
    public void testNavigateToCreateProductForm() {
        productPage.clickAddNewProduct();
        Assert.assertTrue(driver.getCurrentUrl().contains("action=create"),
                "Phải điều hướng sang form thêm mới sản phẩm (?action=create)");
    }
}
