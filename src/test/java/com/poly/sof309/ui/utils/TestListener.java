package com.poly.sof309.ui.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Listener của TestNG (Tuần 4 - Y4): Tự động chụp ảnh màn hình lưu vào thư mục
 * screenshots/ mỗi khi một kịch bản kiểm thử giao diện thất bại.
 */
public class TestListener implements ITestListener {
    private static final Logger LOGGER = Logger.getLogger(TestListener.class.getName());
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    @Override
    public void onTestFailure(ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        if (driver == null) {
            LOGGER.warning("Không thể chụp ảnh màn hình vì WebDriver chưa khởi tạo cho test: " + result.getName());
            return;
        }

        try {
            Path screenshotsDir = Paths.get("screenshots");
            Files.createDirectories(screenshotsDir);

            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            String timestamp = LocalDateTime.now().format(TIME_FORMAT);
            String safeTestName = result.getName().replaceAll("[^a-zA-Z0-9_-]", "_");
            Path destPath = screenshotsDir.resolve(safeTestName + "_" + timestamp + ".png");

            Files.copy(srcFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.info("Đã lưu ảnh chụp lỗi tại: " + destPath.toAbsolutePath());
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Lỗi ghi file ảnh chụp màn hình cho test: " + result.getName(), e);
        }
    }
}
