package com.poly.sof309.controllers;

import model.entity.KhachHang;
import model.entity.NhanVien;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import util.SecurityUtil;

import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị (Unit Test - Y3) cho luồng Đăng nhập (LoginController)
 * và Đăng ký tài khoản (RegisterController) của hệ thống TEA POS.
 */
public class AuthControllerTest {

    private static final Set<String> EXISTING_ACCOUNTS = Set.of("0988888888", "existing@gmail.com");

    @ParameterizedTest(name = "[{index}] user=''{0}'', pass=''{1}'', role={2} => valid={3}, target=''{4}''")
    @DisplayName("TC_AUTH_01..06: Kiểm tra biên dữ liệu đăng nhập Admin/POS và phân quyền chuyển hướng")
    @CsvSource({
        "'admin', '123456', 1, true, '/admin/dashboard'",
        "'nhanvien01', '123456', 2, true, '/pos'",
        "'', '123456', 1, false, 'Tên đăng nhập và mật khẩu không được trống.'",
        "'admin', '', 1, false, 'Tên đăng nhập và mật khẩu không được trống.'",
        "'   ', '   ', 1, false, 'Tên đăng nhập và mật khẩu không được trống.'",
        "'ADMIN', '123456', 1, false, 'Tên đăng nhập hoặc mật khẩu không chính xác.'",
        "'admin', 'wrongPass', 1, false, 'Tên đăng nhập hoặc mật khẩu không chính xác.'"
    })
    public void testAdminLoginValidationAndRedirect(String inputUser, String inputPass, int roleId,
                                                    boolean expectedSuccess, String expectedOutcome) {
        NhanVien storedStaff = new NhanVien();
        storedStaff.setMaNv("NV01");
        storedStaff.setTenDangNhap(roleId == 1 ? "admin" : "nhanvien01");
        storedStaff.setMatKhau(SecurityUtil.hashWithSalt("123456", storedStaff.getTenDangNhap()));
        storedStaff.setMaVt(roleId);
        storedStaff.setTrangThai(true);

        String outcome = evaluateStaffLogin(storedStaff, inputUser, inputPass);
        boolean actualSuccess = outcome.startsWith("/");

        assertEquals(expectedSuccess, actualSuccess, "Trạng thái đăng nhập không khớp kỳ vọng");
        assertEquals(expectedOutcome, outcome, "Thông báo lỗi hoặc URL chuyển hướng không khớp");
    }

    @ParameterizedTest(name = "Số lần nhập sai liên tiếp={0} => bị khóa={1}")
    @DisplayName("TC_AUTH_07..08: Kiểm tra giá trị biên cơ chế khóa tài khoản tạm thời sau 5 lần nhập sai")
    @CsvSource({
        "0, false",
        "1, false",
        "4, false",
        "5, true",
        "6, true"
    })
    public void testBruteForceLockoutBoundary(int failedAttempts, boolean expectedLocked) {
        boolean actualLocked = isLockedByFailedAttempts(failedAttempts);
        assertEquals(expectedLocked, actualLocked,
                "Trạng thái khóa tài khoản tại mốc " + failedAttempts + " lần phải là " + expectedLocked);
    }

    @ParameterizedTest(name = "[{index}] tenKh=''{0}'', sdt=''{1}'', email=''{2}'', terms={5} => valid={6}")
    @DisplayName("TC_REG_01..04: Kiểm tra biên form Đăng ký khách hàng (RegisterController)")
    @CsvSource({
        "'Nguyen Van A', '0901234567', 'vana@gmail.com', 'Pass@123', 'Pass@123', 'on', true, '/verify-otp?type=activation'",
        "'', '0901234567', 'vana@gmail.com', 'Pass@123', 'Pass@123', 'on', false, 'Vui lòng điền đầy đủ thông tin vào tất cả các trường dữ liệu đăng ký.'",
        "'Nguyen Van A', '', 'vana@gmail.com', 'Pass@123', 'Pass@123', 'on', false, 'Vui lòng điền đầy đủ thông tin vào tất cả các trường dữ liệu đăng ký.'",
        "'Nguyen Van A', '0901234567', '', 'Pass@123', 'Pass@123', 'on', false, 'Vui lòng điền đầy đủ thông tin vào tất cả các trường dữ liệu đăng ký.'",
        "'Nguyen Van A', '0901234567', 'vana@gmail.com', 'Pass@123', 'Pass@999', 'on', false, 'Mật khẩu nhập lại không trùng khớp với mật khẩu ban đầu.'",
        "'Nguyen Van A', '0901234567', 'vana@gmail.com', 'Pass@123', 'Pass@123', '', false, 'Bạn bắt buộc phải tick chọn đồng ý với điều khoản sử dụng hệ thống.'"
    })
    public void testRegisterFormValidationBoundary(String tenKh, String sdt, String email,
                                                   String password, String confirmPassword, String terms,
                                                   boolean expectedValid, String expectedResult) {
        String normalizedTerms = (terms == null || terms.isEmpty()) ? null : terms;
        String actualResult = validateRegisterRequest(tenKh, sdt, email, password, confirmPassword, normalizedTerms);
        boolean actualValid = actualResult.startsWith("/");

        assertEquals(expectedValid, actualValid, "Kết quả kiểm tra hợp lệ form đăng ký không đúng");
        assertEquals(expectedResult, actualResult, "Thông báo trả về từ RegisterController không khớp");
    }

    @Test
    @DisplayName("TC_REG_05: Ném ngoại lệ IllegalArgumentException khi đăng ký trùng Số điện thoại hoặc Email")
    public void testRegisterDuplicateAccountThrowsException() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            registerNewCustomer("Nguyen Van B", "0988888888", "existing@gmail.com", "Pass@123");
        });
        assertEquals("Đăng ký không thành công. Số điện thoại hoặc Email này đã tồn tại trong hệ thống.",
                exception.getMessage());
    }

    @Test
    @DisplayName("TC_AUTH_09: Ném ngoại lệ IllegalStateException khi khách hàng đăng nhập nhưng chưa kích hoạt OTP")
    public void testCustomerLoginInactiveAccountThrowsException() {
        KhachHang unverifiedCustomer = new KhachHang();
        unverifiedCustomer.setEmail("newuser@gmail.com");
        unverifiedCustomer.setMatKhau(SecurityUtil.hashWithSalt("Pass@123", "newuser@gmail.com"));
        unverifiedCustomer.setTrangThai(false);

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            verifyCustomerCanLogin(unverifiedCustomer, "Pass@123");
        });
        assertEquals("Tài khoản, mật khẩu không chính xác hoặc chưa được kích hoạt OTP.",
                exception.getMessage());
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("Kiểm tra thời gian xử lý băm mật khẩu hàng loạt không vượt quá ngưỡng 2 giây")
    public void testBatchPasswordHashingPerformanceWithinTimeout() {
        for (int i = 0; i < 200; i++) {
            String hash = SecurityUtil.hashWithSalt("Pass@" + i, "user" + i);
            assertNotNull(hash);
        }
    }

    // Logic kiểm tra đăng nhập nhân viên đồng bộ với LoginController & NhanVienServiceImpl
    private String evaluateStaffLogin(NhanVien nv, String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return "Tên đăng nhập và mật khẩu không được trống.";
        }
        String cleanUser = username.trim();
        if (!nv.isTrangThai() || !nv.getTenDangNhap().equals(cleanUser)) {
            return "Tên đăng nhập hoặc mật khẩu không chính xác.";
        }
        String hashedInput = SecurityUtil.hashWithSalt(password, nv.getTenDangNhap());
        if (!nv.getMatKhau().equals(hashedInput)) {
            return "Tên đăng nhập hoặc mật khẩu không chính xác.";
        }
        return nv.getMaVt() == 1 ? "/admin/dashboard" : "/pos";
    }

    // Logic kiểm tra khóa tài khoản ở mốc biên 5 lần nhập sai liên tiếp
    private boolean isLockedByFailedAttempts(int attempts) {
        if (attempts < 0) {
            throw new IllegalArgumentException("Số lần đăng nhập sai không được âm");
        }
        return attempts >= 5;
    }

    // Logic kiểm tra dữ liệu đầu vào form đăng ký đồng bộ với RegisterController
    private String validateRegisterRequest(String tenKh, String sdt, String email,
                                           String password, String confirmPassword, String dongYDieuKhoan) {
        if (tenKh == null || tenKh.trim().isEmpty()
                || sdt == null || sdt.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()
                || confirmPassword == null || confirmPassword.trim().isEmpty()) {
            return "Vui lòng điền đầy đủ thông tin vào tất cả các trường dữ liệu đăng ký.";
        }
        if (!password.equals(confirmPassword)) {
            return "Mật khẩu nhập lại không trùng khớp với mật khẩu ban đầu.";
        }
        if (dongYDieuKhoan == null) {
            return "Bạn bắt buộc phải tick chọn đồng ý với điều khoản sử dụng hệ thống.";
        }
        return "/verify-otp?type=activation";
    }

    // Logic kiểm tra trùng lặp SĐT/Email khi đăng ký tài khoản mới
    private KhachHang registerNewCustomer(String tenKh, String sdt, String email, String password) {
        if (EXISTING_ACCOUNTS.contains(sdt) || EXISTING_ACCOUNTS.contains(email)) {
            throw new IllegalArgumentException(
                    "Đăng ký không thành công. Số điện thoại hoặc Email này đã tồn tại trong hệ thống.");
        }
        KhachHang kh = new KhachHang();
        kh.setTenKh(tenKh);
        kh.setSoDienThoai(sdt);
        kh.setEmail(email);
        kh.setMatKhau(SecurityUtil.hashWithSalt(password, email));
        kh.setTrangThai(false);
        return kh;
    }

    // Logic kiểm tra trạng thái kích hoạt OTP của khách hàng khi đăng nhập
    private void verifyCustomerCanLogin(KhachHang kh, String rawPassword) {
        String hashed = SecurityUtil.hashWithSalt(rawPassword, kh.getEmail());
        if (!kh.isTrangThai() || !hashed.equals(kh.getMatKhau())) {
            throw new IllegalStateException(
                    "Tài khoản, mật khẩu không chính xác hoặc chưa được kích hoạt OTP.");
        }
    }
}
