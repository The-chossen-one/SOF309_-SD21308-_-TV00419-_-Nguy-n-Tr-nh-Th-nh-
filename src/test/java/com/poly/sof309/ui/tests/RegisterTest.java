package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.RegisterPage;
import com.poly.sof309.ui.utils.DriverManager;
import com.poly.sof309.ui.utils.TestListener;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.*;

/**
 * Kịch bản kiểm thử giao diện Đăng ký khách hàng bằng Selenium POM + TestNG (Tuần 3 & Tuần 4 - Y4).
 */
@Listeners(TestListener.class)
public class RegisterTest {
    private static final String BASE_URL = System.getProperty("app.baseUrl", "http://localhost:8080");
    private WebDriver driver;
    private RegisterPage registerPage;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        if (!DriverManager.isServerReachable("localhost", 8080, 1500)) {
            throw new SkipException("Bỏ qua UI test vì máy chủ Web localhost:8080 chưa khởi động.");
        }
        driver = DriverManager.initDriver();
        registerPage = new RegisterPage(driver);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }

    @Test(groups = {"regression"}, description = "TC_REG_03: Báo lỗi SweetAlert2 khi mật khẩu xác nhận không trùng khớp")
    public void testRegisterMismatchPasswordUI() {
        registerPage.open(BASE_URL);
        registerPage.register("Nguyen Van A", "0901234567", "test_mismatch@gmail.com",
                "Pass@1234", "Pass@9999", true);

        String popupText = registerPage.getPopupMessage();
        Assert.assertTrue(popupText.contains("không khớp"),
                "Thông báo lỗi xác nhận mật khẩu phải hiển thị đúng nội dung trên register.jsp");
    }

    @Test(groups = {"regression"}, description = "Kiểm tra biên phía client: Số điện thoại dưới 10 chữ số bị chặn submit")
    public void testRegisterShortPhoneNumberUI() {
        registerPage.open(BASE_URL);
        registerPage.register("Nguyen Van B", "090123", "test_shortphone@gmail.com",
                "Pass@1234", "Pass@1234", true);

        String popupText = registerPage.getPopupMessage();
        Assert.assertTrue(popupText.contains("10 đến 11 chữ số"),
                "Số điện thoại ngắn hơn 10 chữ số phải bị chặn kèm cảnh báo");
    }
}
