# Nhật ký AI: Thiết kế Kế hoạch Kiểm thử (Test Plan) & Bộ Kịch bản Kiểm thử (Test Cases) bằng RAG

## 1. Ngữ cảnh & Mục tiêu
- **Giai đoạn:** Tuần 1 - Yêu cầu Y2 (Thiết kế Test Plan & Test Case bằng AI RAG).
- **Mục tiêu:** Đưa đặc tả nghiệp vụ thực tế của hệ thống **TEA POS - Quản Lý Quán Trà Sữa & Cafe** (`docs/SPECIFICATIONS.md`) làm ngữ cảnh (Context) cho AI để sinh ra Kế hoạch kiểm thử (`docs/TEST_PLAN.md`) và Bộ kịch bản kiểm thử (`docs/TEST_CASES.md`) áp dụng hai kỹ thuật **Phân vùng tương đương (Equivalence Partitioning)** và **Phân tích giá trị biên (Boundary Value Analysis)**.
- **Các phân hệ áp dụng:**
  1. Đăng nhập Nhân viên/Admin (`/login`) và Khách hàng (`/customer/login`).
  2. Đăng ký Khách hàng và kích hoạt OTP (`/register`).
  3. Quản lý Sản phẩm CRUD (`/admin/sanpham`).

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Bạn là QA Lead. Dưới đây là đặc tả nghiệp vụ dự án Web TEA POS (Hệ thống quản lý quán trà sữa & cafe viết bằng Java 17, Jakarta Servlet/JSP, SQL Server) của tôi trong file `docs/SPECIFICATIONS.md`:
> - Đăng nhập (`/login`, `/customer/login`): Kiểm tra trống username/password, phân biệt chữ hoa/thường `tenDangNhap`, khóa tạm thời 5 phút nếu nhập sai 5 lần liên tiếp, phân quyền chuyển hướng `/admin/dashboard` (maVt=1) hoặc `/pos` (maVt!=1), khách hàng phải kích hoạt OTP (`trangThai=true`) mới đăng nhập được.
> - Đăng ký (`/register`): Bắt buộc điền đủ 5 trường (`tenKh`, `soDienThoai`, `email`, `password`, `confirmPassword`), kiểm tra `password` trùng `confirmPassword`, bắt buộc tick checkbox `dongYDieuKhoan`, kiểm tra trùng SĐT hoặc Email trong DB, gửi OTP chuyển hướng `/verify-otp?type=activation`.
> - CRUD Sản phẩm (`/admin/sanpham`): Thêm mới bắt buộc có `tenSp`, `maDm` và ít nhất 1 kích cỡ kèm giá bán; Cập nhật bắt buộc có ít nhất 1 kích cỡ bật trạng thái 'Mở bán'; Xóa sản phẩm tự động phân nhánh Xóa mềm (`softdeletesuccess`) nếu đã có trong `CHI_TIET_DON_HANG` và Xóa cứng (`harddeletesuccess`) nếu chưa từng giao dịch.
> Hãy áp dụng kỹ thuật Phân vùng tương đương và Phân tích giá trị biên để thiết kế Test Plan và Bộ Test Case chi tiết (tối thiểu 20 Test Cases) cho Controller và UI."

---

## 3. Kết quả do AI sinh ra (Raw Output)
AI đã sinh ra bản thảo ban đầu gồm:
- Kế hoạch kiểm thử (`TEST_PLAN.md`) chia theo 3 mục tiêu: Unit Test JUnit 5, Automation UI Selenium POM và GitHub Actions CI/CD.
- Danh sách các Test Case cơ bản cho Login, Register và CRUD Sản phẩm với các trường dữ liệu chung (`username`, `password`, `productName`, `price`).

---

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Những điểm bản nháp đầu cần hiệu chỉnh lại cho khớp 100% với code thực tế của TEA POS:**
  1. **Tên tham số request (`request.getParameter`) và URL:** Đồng bộ chính xác tên biến trong `RegisterController.java` (`tenKh`, `soDienThoai`, `email`, `password`, `confirmPassword`, `dongYDieuKhoan`) và `SanPhamController.java` (`tenSp`, `maDm`, `size_active_<maSize>`, `size_price_<maSize>`, `size_status_<maSize>`).
  2. **Thông báo lỗi tiếng Việt nguyên văn trong Controller:** Đối chiếu từng câu thông báo lỗi trong `LoginController.java`, `RegisterController.java` và `SanPhamController.java` (ví dụ: `"Tên đăng nhập và mật khẩu không được trống."`, `"Bạn bắt buộc phải tick chọn đồng ý với điều khoản sử dụng hệ thống."`, `"Lỗi cấu hình: Sản phẩm bắt buộc phải bật nút gạt 'Mở bán' cho ít nhất một mốc kích cỡ!"`) để khi viết Assert trong JUnit 5 và Selenium ở Tuần 2 - Tuần 3 khớp chính xác tuyệt đối.
  3. **Bổ sung các ca kiểm thử giá trị biên (BVA) đặc thù của dự án:**
     - Biên khóa tài khoản brute-force trong `NhanVienServiceImpl`: Sai 4 lần (chưa khóa) vs Sai 5 lần (bắt đầu khóa 5 phút).
     - Biên số lượng kích cỡ sản phẩm trong `SanPhamController`: Chọn 0 kích cỡ (báo lỗi) vs Chọn 1 kích cỡ (thành công), và biên số kích cỡ bật "Mở bán" khi cập nhật (0 kích cỡ mở bán vs $\ge 1$ kích cỡ mở bán).
- **Tài liệu hoàn thiện sau khi chỉnh sửa:** Đã cập nhật trực tiếp vào [docs/SPECIFICATIONS.md](../SPECIFICATIONS.md), [docs/TEST_PLAN.md](../TEST_PLAN.md) và [docs/TEST_CASES.md](../TEST_CASES.md).
