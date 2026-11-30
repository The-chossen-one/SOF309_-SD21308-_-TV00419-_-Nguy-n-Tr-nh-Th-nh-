package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.utils.DriverManager;
import com.poly.sof309.ui.utils.TestListener;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.*;

/**
 * Kịch bản kiểm thử giao diện Đăng nhập bằng Selenium POM + TestNG (Tuần 3 & Tuần 4 - Y4).
 * Áp dụng: Groups (smoke/regression), DataProvider (Data-Driven) và TestListener chụp ảnh lỗi.
 */
@Listeners(TestListener.class)
public class LoginTest {
    private static final String BASE_URL = System.getProperty("app.baseUrl", "http://localhost:8080");
    private WebDriver driver;
    private LoginPage loginPage;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        if (!DriverManager.isServerReachable("localhost", 8080, 1500)) {
            throw new SkipException("Bỏ qua UI test vì máy chủ Web localhost:8080 chưa khởi động.");
        }
        driver = DriverManager.initDriver();
        loginPage = new LoginPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }

    @DataProvider(name = "loginAccounts")
    public Object[][] getLoginAccounts() {
        return new Object[][]{
                {"admin", "123456", true},
                {"admin", "wrongPass", false},
                {"ADMIN", "123456", false}
        };
    }

    @Test(dataProvider = "loginAccounts", groups = {"smoke"}, description = "TC_AUTH_01/06: Data-Driven kiểm thử đăng nhập nhiều bộ tài khoản")
    public void testLoginDataDriven(String username, String password, boolean expectedSuccess) {
        loginPage.open(BASE_URL);
        loginPage.login(username, password);

        String currentUrl = driver.getCurrentUrl();
        if (expectedSuccess) {
            boolean redirected = currentUrl.contains("/admin/dashboard") || currentUrl.contains("/pos");
            Assert.assertTrue(redirected, "Đăng nhập hợp lệ phải chuyển sang /admin/dashboard hoặc /pos");
        } else {
            String errorMsg = loginPage.getErrorMessage();
            Assert.assertFalse(errorMsg.isEmpty(), "Đăng nhập sai phải hiển thị thông báo lỗi SweetAlert2");
        }
    }

    @Test(groups = {"regression"}, description = "TC_AUTH_04: Đăng nhập thất bại khi bỏ trống mật khẩu")
    public void testLoginEmptyPasswordUI() {
        loginPage.open(BASE_URL);
        loginPage.login("admin", "");
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"),
                "Khi bỏ trống mật khẩu, trình duyệt phải giữ nguyên ở màn hình /login");
    }
}
