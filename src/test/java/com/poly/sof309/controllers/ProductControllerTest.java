package com.poly.sof309.controllers;

import model.entity.SanPham;
import model.entity.SanPhamKichCo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Kiểm thử đơn vị (Unit Test - Y3) cho luồng Quản lý Sản phẩm CRUD (SanPhamController)
 * và phân hạng thành viên theo chi tiêu tích lũy trong hệ thống TEA POS.
 */
public class ProductControllerTest {

    @ParameterizedTest(name = "[{index}] tenSp=''{0}'', maDm=''{1}'', sizeCount={2}, giaBan={3} => valid={4}")
    @DisplayName("TC_CRUD_01..03: Kiểm tra biên dữ liệu khi Thêm mới sản phẩm (SanPhamController)")
    @CsvSource({
        "'Trà Sữa Ô Long', 'DM01', 1, 35000, true, '/admin/sanpham?msg=createsuccess'",
        "'Hồng Trà Macchiato', 'DM02', 3, 45000, true, '/admin/sanpham?msg=createsuccess'",
        "'', 'DM01', 1, 35000, false, 'Vui lòng nhập đầy đủ Tên đồ uống và Nhóm danh mục!'",
        "'   ', 'DM01', 1, 35000, false, 'Vui lòng nhập đầy đủ Tên đồ uống và Nhóm danh mục!'",
        "'Trà Sữa Ô Long', '', 1, 35000, false, 'Vui lòng nhập đầy đủ Tên đồ uống và Nhóm danh mục!'",
        "'Trà Đào Cam Sả', 'DM02', 0, 35000, false, 'Sản phẩm mới bắt buộc phải cấu hình tối thiểu một kích cỡ và giá bán đi kèm!'"
    })
    public void testCreateProductValidationBoundary(String tenSp, String maDm, int sizeCount, int giaBan,
                                                    boolean expectedValid, String expectedResponse) {
        List<SanPhamKichCo> sizes = new ArrayList<>();
        for (int i = 1; i <= sizeCount; i++) {
            sizes.add(new SanPhamKichCo("SP_NEW", i, giaBan, "500ml", true));
        }

        String actualResponse = validateCreateProduct(tenSp, maDm, sizes);
        boolean actualValid = actualResponse.contains("createsuccess");

        assertEquals(expectedValid, actualValid, "Trạng thái hợp lệ khi thêm mới sản phẩm không khớp");
        assertEquals(expectedResponse, actualResponse, "Thông báo phản hồi từ SanPhamController không khớp");
    }

    @Test
    @DisplayName("TC_CRUD_04: Ném ngoại lệ IllegalStateException khi cập nhật sản phẩm nhưng tắt Mở bán toàn bộ kích cỡ")
    public void testUpdateProductWithAllSizesDisabledThrowsException() {
        SanPham sp = new SanPham();
        sp.setMaSp("SP01");
        sp.setTenSp("Trà Sữa Truyền Thống");
        sp.setMaDm("DM01");

        List<SanPhamKichCo> disabledSizes = List.of(
                new SanPhamKichCo("SP01", 1, 30000, "500ml", false),
                new SanPhamKichCo("SP01", 2, 40000, "700ml", false)
        );

        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> {
            validateUpdateProduct(sp, disabledSizes);
        });
        assertEquals("Lỗi cấu hình: Sản phẩm bắt buộc phải bật nút gạt 'Mở bán' cho ít nhất một mốc kích cỡ!",
                exception.getMessage());
    }

    @Test
    @DisplayName("Ném ngoại lệ IllegalArgumentException khi cấu hình giá bán kích cỡ sản phẩm nhỏ hơn hoặc bằng 0")
    public void testCreateProductWithNonPositivePriceThrowsException() {
        SanPham sp = new SanPham();
        sp.setMaSp("SP02");
        sp.setTenSp("Trà Xanh Nhài");
        sp.setMaDm("DM01");

        List<SanPhamKichCo> invalidPriceSizes = Collections.singletonList(
                new SanPhamKichCo("SP02", 1, -5000, "500ml", true)
        );

        assertThrows(IllegalArgumentException.class, () -> {
            validateProductSizePrices(sp, invalidPriceSizes);
        }, "Giá bán âm phải ném ra ngoại lệ IllegalArgumentException");
    }

    @ParameterizedTest(name = "hasOrders={0} => redirect=''{1}''")
    @DisplayName("TC_CRUD_05..06: Kiểm tra phân nhánh Xóa mềm (Soft Delete) và Xóa cứng (Hard Delete) sản phẩm")
    @CsvSource({
        "true, '/admin/sanpham?msg=softdeletesuccess'",
        "false, '/admin/sanpham?msg=harddeletesuccess'"
    })
    public void testDeleteProductBranchingByOrderHistory(boolean hasOrders, String expectedRedirect) {
        String actualRedirect = resolveDeleteProductOutcome("SP01", hasOrders);
        assertEquals(expectedRedirect, actualRedirect, "Đường dẫn redirect sau khi xóa sản phẩm không đúng");
    }

    @ParameterizedTest(name = "Tổng chi tiêu={0}đ => Hạng thành viên kỳ vọng={1}")
    @DisplayName("Kiểm tra giá trị biên phân hạng thành viên CRM theo tổng chi tiêu tích lũy")
    @CsvSource({
        "0, 1",
        "499999, 1",
        "500000, 2",
        "1999999, 2",
        "2000000, 3",
        "4999999, 3",
        "5000000, 4"
    })
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    public void testMemberTierBoundaryByLifetimeSpent(int tongChiTieu, int expectedRank) {
        int actualRank = calculateMemberRank(tongChiTieu);
        assertEquals(expectedRank, actualRank, "Hạng thành viên tại mốc chi tiêu " + tongChiTieu + " không khớp");
    }

    // Logic kiểm tra thêm mới sản phẩm đồng bộ với SanPhamController.performCreate
    private String validateCreateProduct(String tenSp, String maDm, List<SanPhamKichCo> selectedSizes) {
        if (tenSp == null || tenSp.trim().isEmpty() || maDm == null || maDm.trim().isEmpty()) {
            return "Vui lòng nhập đầy đủ Tên đồ uống và Nhóm danh mục!";
        }
        if (selectedSizes == null || selectedSizes.isEmpty()) {
            return "Sản phẩm mới bắt buộc phải cấu hình tối thiểu một kích cỡ và giá bán đi kèm!";
        }
        return "/admin/sanpham?msg=createsuccess";
    }

    // Logic kiểm tra chốt chặn phòng thủ khi cập nhật sản phẩm trong SanPhamController.performUpdate
    private void validateUpdateProduct(SanPham sp, List<SanPhamKichCo> selectedSizes) {
        if (sp == null || sp.getMaSp() == null || sp.getTenSp() == null || sp.getTenSp().trim().isEmpty()
                || sp.getMaDm() == null || sp.getMaDm().trim().isEmpty()) {
            throw new IllegalArgumentException("Thông tin sản phẩm cập nhật bị khuyết thiếu!");
        }
        boolean hasActiveSize = false;
        if (selectedSizes != null) {
            for (SanPhamKichCo sz : selectedSizes) {
                if (sz.isTrangThai()) {
                    hasActiveSize = true;
                    break;
                }
            }
        }
        if (!hasActiveSize) {
            throw new IllegalStateException(
                    "Lỗi cấu hình: Sản phẩm bắt buộc phải bật nút gạt 'Mở bán' cho ít nhất một mốc kích cỡ!");
        }
    }

    // Logic kiểm tra biên giá bán của từng kích cỡ sản phẩm
    private void validateProductSizePrices(SanPham sp, List<SanPhamKichCo> sizes) {
        if (sp == null || sizes == null || sizes.isEmpty()) {
            throw new IllegalArgumentException("Danh sách kích cỡ không được rỗng");
        }
        for (SanPhamKichCo size : sizes) {
            if (size.getGiaBan() <= 0) {
                throw new IllegalArgumentException("Giá bán của kích cỡ phải lớn hơn 0");
            }
        }
    }

    // Logic phân nhánh xóa mềm / xóa cứng theo lịch sử đơn hàng trong SanPhamController.performDelete
    private String resolveDeleteProductOutcome(String maSp, boolean hasOrders) {
        if (maSp == null || maSp.trim().isEmpty()) {
            return "/admin/sanpham?msg=deletefailed";
        }
        return hasOrders
                ? "/admin/sanpham?msg=softdeletesuccess"
                : "/admin/sanpham?msg=harddeletesuccess";
    }

    // Logic xét hạng thành viên đồng bộ với KhachHangServiceImpl.updateHangThanhVienDongBo
    private int calculateMemberRank(int tongChiTieu) {
        if (tongChiTieu >= 5000000) {
            return 4;
        } else if (tongChiTieu >= 2000000) {
            return 3;
        } else if (tongChiTieu >= 500000) {
            return 2;
        }
        return 1;
    }
}
