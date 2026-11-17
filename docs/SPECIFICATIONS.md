# ĐẶC TẢ NGHIỆP VỤ WEB CÁ NHÂN (SPECIFICATIONS)
> *Dùng làm ngữ cảnh (Context) gửi cho AI để sinh Test Plan & Test Case chính xác theo dự án riêng của bạn.*

---

## 1. THÔNG TIN DỰ ÁN
* **Tên đề tài:** TEA POS - Hệ Thống Quản Lý Quán Trà Sữa & Cafe (POS & Customer Portal)
* **Công nghệ:** Java 17, Jakarta Servlet 6.0, JSP / JSTL 3.0, SQL Server (`mssql-jdbc`), HikariCP, Gson, Jakarta Mail
* **URL chạy local:** `http://localhost:8080`

## 2. QUY TẮC NGHIỆP VỤ (BUSINESS RULES)

### 2.1. Chức năng Đăng nhập (`LoginController` & `NhanVienServiceImpl` / `KhachHangServiceImpl`)
* **Đường dẫn (URL):**
  * Đăng nhập Quản trị / Nhân viên: `GET/POST /login` (View: `/views/auth/login_admin.jsp`)
  * Đăng nhập Khách hàng: `GET/POST /customer/login` (View: `/views/auth/login_customer.jsp`)
  * Đăng xuất: `GET /logout`
* **Các trường dữ liệu đầu vào:** `username` (Tên đăng nhập của nhân viên hoặc Email/SĐT của khách hàng), `password` (Mật khẩu).
* **Ràng buộc & Xử lý nghiệp vụ:**
  1. **Kiểm tra rỗng:**
     * Tại `/login`: Nếu `username` hoặc `password` là `null` hoặc chỉ chứa khoảng trắng (`trim().isEmpty()`), trả về thông báo lỗi `"Tên đăng nhập và mật khẩu không được trống."`.
     * Tại `/customer/login`: Nếu `username` hoặc `password` trống, trả về thông báo lỗi `"Email/Số điện thoại và mật khẩu không được trống."`.
  2. **So khớp phân biệt chữ hoa/thường (Case-Sensitive) và băm mật khẩu:**
     * Hệ thống tự động `trim()` khoảng trắng hai đầu của `username`, nhưng kiểm tra khớp chính xác từng ký tự hoa/thường (`nv.getTenDangNhap().equals(cleanUsername)`).
     * Mật khẩu được băm SHA-256 kèm Salt (`SecurityUtil.hashWithSalt(password, salt)`).
  3. **Cơ chế khóa tài khoản tạm thời (Brute-force Protection):**
     * Nếu nhân viên nhập sai mật khẩu (hoặc sai chữ hoa/thường của tên đăng nhập) liên tiếp **5 lần** (`attempts >= 5`), tài khoản bị khóa tạm thời **5 phút** (`300 giây`).
     * Khi đăng nhập vào tài khoản đang bị khóa, hệ thống chặn ngay và báo: `"Tài khoản bị tạm khóa. Vui lòng thử lại sau <remainTime> giây."`.
  4. **Phân quyền chuyển hướng sau đăng nhập:**
     * Nhân viên có `maVt == 1` (Admin) $\rightarrow$ chuyển hướng tới `/admin/dashboard`.
     * Nhân viên có `maVt != 1` (Thu ngân / Pha chế) $\rightarrow$ chuyển hướng tới `/pos`.
     * Khách hàng đã kích hoạt OTP (`trangThai == true`) $\rightarrow$ chuyển hướng tới `/home` và nạp số lượng giỏ hàng `customerCartCount`. Nếu sai hoặc chưa kích hoạt OTP $\rightarrow$ báo `"Tài khoản, mật khẩu không chính xác hoặc chưa được kích hoạt OTP."`.

### 2.2. Chức năng Đăng ký Khách hàng (`RegisterController` & `KhachHangServiceImpl`)
* **Đường dẫn (URL):** `GET/POST /register` (View: `/views/auth/register.jsp`)
* **Các trường dữ liệu đầu vào:** `tenKh` (Họ tên khách hàng), `soDienThoai` (Số điện thoại), `email` (Địa chỉ email), `password` (Mật khẩu), `confirmPassword` (Mật khẩu xác nhận), `dongYDieuKhoan` (Checkbox đồng ý điều khoản).
* **Ràng buộc & Xử lý nghiệp vụ:**
  1. **Kiểm tra bắt buộc nhập (Required Fields):** Nếu bất kỳ trường nào trong 5 trường (`tenKh`, `soDienThoai`, `email`, `password`, `confirmPassword`) bị `null` hoặc rỗng sau khi `trim()`, trả về lỗi `"Vui lòng điền đầy đủ thông tin vào tất cả các trường dữ liệu đăng ký."` và giữ lại giá trị đã nhập (`tenKh`, `soDienThoai`, `email`).
  2. **Kiểm tra trùng khớp mật khẩu:** Nếu `!password.equals(confirmPassword)`, trả về lỗi `"Mật khẩu nhập lại không trùng khớp với mật khẩu ban đầu."`.
  3. **Kiểm tra đồng ý điều khoản:** Nếu `dongYDieuKhoan == null` (chưa tick checkbox), trả về lỗi `"Bạn bắt buộc phải tick chọn đồng ý với điều khoản sử dụng hệ thống."`.
  4. **Kiểm tra trùng lặp dữ liệu (Duplicate Check):** Gọi `khachHangRepository.checkTrungSdtOrEmail(sdt, email, null)`. Nếu SĐT hoặc Email đã tồn tại trong CSDL, trả về `null` và báo lỗi `"Đăng ký không thành công. Số điện thoại hoặc Email này đã tồn tại trong hệ thống."`.
  5. **Khởi tạo tài khoản & OTP:** Khi hợp lệ, tạo khách hàng mới ở trạng thái chờ kích hoạt (`trangThai = false`, `diemTichLuy = 0`, `maHang = 1`), gửi mã OTP 6 chữ số (hiệu lực 5 phút) qua email và chuyển hướng tới `/verify-otp?type=activation`.

### 2.3. Chức năng CRUD Sản phẩm (`SanPhamController` & `SanPhamServiceImpl`)
* **Đường dẫn (URL):** `GET/POST /admin/sanpham` (View danh sách: `/views/admin/san_pham.jsp`, View form: `/views/admin/sanpham-form.jsp`)
* **Các thao tác & Quy tắc nghiệp vụ:**
  1. **Hiển thị danh sách (`GET /admin/sanpham?action=list`):** Hiển thị danh sách sản phẩm kèm danh sách kích cỡ & giá bán (`sizesList`) và danh mục (`categories`).
  2. **Thêm mới sản phẩm (`POST /admin/sanpham?action=create`):**
     * Bắt buộc nhập `tenSp` (Tên đồ uống) và `maDm` (Mã danh mục). Nếu trống $\rightarrow$ báo lỗi `"Vui lòng nhập đầy đủ Tên đồ uống và Nhóm danh mục!"`.
     * Bắt buộc chọn tối thiểu **1 kích cỡ** (`size_active_<maSize>`) kèm giá bán hợp lệ (`size_price_<maSize>` kiểu số nguyên). Nếu danh sách `selectedSizes` rỗng $\rightarrow$ báo lỗi `"Sản phẩm mới bắt buộc phải cấu hình tối thiểu một kích cỡ và giá bán đi kèm!"`.
     * Khi thành công $\rightarrow$ chuyển hướng `/admin/sanpham?msg=createsuccess`.
  3. **Cập nhật sản phẩm (`POST /admin/sanpham?action=edit`):**
     * Bắt buộc có `maSp`, `tenSp`, `maDm`. Nếu thiếu $\rightarrow$ báo lỗi `"Thông tin sản phẩm cập nhật bị khuyết thiếu!"`.
     * Bắt buộc có ít nhất 1 kích cỡ đang bật trạng thái Mở bán (`size.isTrangThai() == true`). Nếu tất cả kích cỡ đều tắt mở bán $\rightarrow$ báo lỗi `"Lỗi cấu hình: Sản phẩm bắt buộc phải bật nút gạt 'Mở bán' cho ít nhất một mốc kích cỡ!"`.
     * Khi thành công $\rightarrow$ chuyển hướng `/admin/sanpham?msg=updatesuccess`.
  4. **Xóa sản phẩm (`GET /admin/sanpham?action=delete&id=<maSp>`):**
     * Kiểm tra lịch sử đơn hàng trong bảng `CHI_TIET_DON_HANG`:
       * Nếu sản phẩm **đã từng phát sinh đơn hàng** (`hasOrders == true`): Thực hiện **Xóa mềm (Soft Delete)** bằng cách chuyển `trang_thai = 0` và chuyển hướng `/admin/sanpham?msg=softdeletesuccess`.
       * Nếu sản phẩm **chưa từng giao dịch** (`hasOrders == false`): Thực hiện **Xóa cứng (Hard Delete)** trong transaction (`SAN_PHAM_KICH_CO` và `SAN_PHAM`) và chuyển hướng `/admin/sanpham?msg=harddeletesuccess`.
