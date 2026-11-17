package com.poly.sof309.controllers;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import util.SecurityUtil;
import util.WebUtil;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị cơ bản cho các tiện ích dùng chung trong Controller (SecurityUtil & WebUtil).
 */
public class SampleControllerTest {

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("TC_AUTH_01: Kiểm tra băm mật khẩu SHA-256 kèm Salt và đối chiếu mật khẩu hợp lệ")
    public void testPasswordHashingAndVerificationSuccess() {
        String username = "admin";
        String rawPassword = "123456";

        String hashedPassword = SecurityUtil.hashWithSalt(rawPassword, username);
        assertNotNull(hashedPassword, "Chuỗi băm mật khẩu không được null");
        assertEquals(64, hashedPassword.length(), "Mã băm SHA-256 phải có độ dài 64 ký tự hex");
        assertTrue(SecurityUtil.checkPassword(rawPassword, hashedPassword, username),
                "Đối chiếu mật khẩu đúng phải trả về true");
    }

    @Test
    @DisplayName("TC_AUTH_02: Kiểm tra đối chiếu mật khẩu thất bại khi để trống hoặc sai mật khẩu")
    public void testPasswordVerificationFailure() {
        String username = "admin";
        String hashedPassword = SecurityUtil.hashWithSalt("123456", username);

        assertFalse(SecurityUtil.checkPassword("", hashedPassword, username),
                "Mật khẩu rỗng không được khớp với mật khẩu đã lưu");
        assertFalse(SecurityUtil.checkPassword("wrongPass", hashedPassword, username),
                "Mật khẩu sai không được khớp với mật khẩu đã lưu");
        assertNull(SecurityUtil.hashSHA256("   "),
                "Băm chuỗi chỉ chứa khoảng trắng phải trả về null");
    }

    @ParameterizedTest(name = "Chuỗi input=''{0}'', default={1} => kỳ vọng={2}")
    @DisplayName("Kiểm tra biên hàm WebUtil.parseIntSafe khi xử lý tham số request")
    @CsvSource({
        "'0', 10, 0",
        "'35000', 0, 35000",
        "'  45000  ', 0, 45000",
        "'', 5, 5",
        "'   ', 5, 5",
        "'abc', 1, 1"
    })
    public void testParseIntSafeBoundary(String input, int defaultValue, int expected) {
        int actual = WebUtil.parseIntSafe(input, defaultValue);
        assertEquals(expected, actual, "Kết quả chuyển đổi số nguyên an toàn phải khớp kỳ vọng");
    }
}

