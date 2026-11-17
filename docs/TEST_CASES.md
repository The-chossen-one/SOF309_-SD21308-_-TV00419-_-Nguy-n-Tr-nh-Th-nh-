# BỘ KỊCH BẢN KIỂM THỬ (TEST CASES)

> **Dự án:** TEA POS - Hệ Thống Quản Lý Quán Trà Sữa & Cafe  
> **Kỹ thuật áp dụng:** Phân vùng tương đương (EP) & Phân tích giá trị biên (BVA)

---

## 1. PHÂN HỆ ĐĂNG NHẬP (`LoginController` & `NhanVienServiceImpl` / `KhachHangServiceImpl`)

| Test Case ID | Chức năng | Mô tả ca kiểm thử | Loại test (Pos/Neg) | Các bước thực hiện | Dữ liệu kiểm thử (Test Data) | Kết quả mong đợi | Trạng thái (Pass/Fail) |
| :---: | :---: | :--- | :---: | :--- | :--- | :--- | :---: |
| **TC_AUTH_01** | Login Admin | Đăng nhập thành công với tài khoản Quản trị viên (`maVt = 1`) | Positive | 1. Mở `/login`<br>2. Nhập `username` và `password` đúng<br>3. Bấm nút Đăng nhập | `username = "admin"`<br>`password = "123456"` | Đăng nhập thành công, lưu `session.user`, chuyển hướng tới `/admin/dashboard` | Pass |
| **TC_AUTH_02** | Login POS | Đăng nhập thành công với tài khoản Nhân viên thu ngân (`maVt = 2`) | Positive | 1. Mở `/login`<br>2. Nhập `username` và `password` nhân viên<br>3. Bấm Đăng nhập | `username = "nhanvien01"`<br>`password = "123456"` | Đăng nhập thành công, chuyển hướng tới màn hình bán hàng `/pos` | Pass |
| **TC_AUTH_03** | Login Admin | Đăng nhập thất bại khi để trống Tên đăng nhập (Biên rỗng) | Negative | 1. Mở `/login`<br>2. Để trống `username`, nhập `password`<br>3. Bấm Đăng nhập | `username = ""`<br>`password = "123456"` | Giữ lại trang `/login`, hiển thị lỗi `"Tên đăng nhập và mật khẩu không được trống."` | Pass |
| **TC_AUTH_04** | Login Admin | Đăng nhập thất bại khi để trống Mật khẩu (Biên rỗng) | Negative | 1. Mở `/login`<br>2. Nhập `username`, để trống `password`<br>3. Bấm Đăng nhập | `username = "admin"`<br>`password = ""` | Giữ lại trang `/login`, hiển thị lỗi `"Tên đăng nhập và mật khẩu không được trống."` | Pass |
| **TC_AUTH_05** | Login Admin | Đăng nhập thất bại khi chỉ nhập khoảng trắng (Biên whitespace) | Negative | 1. Mở `/login`<br>2. Nhập khoảng trắng vào `username` và `password`<br>3. Bấm Đăng nhập | `username = "   "`<br>`password = "   "` | Giữ lại trang `/login`, hiển thị lỗi `"Tên đăng nhập và mật khẩu không được trống."` | Pass |
| **TC_AUTH_06** | Login Admin | Đăng nhập thất bại khi nhập sai chữ hoa/thường của `username` (Case-sensitive) | Negative | 1. Mở `/login`<br>2. Nhập `username` viết hoa `"ADMIN"`<br>3. Nhập đúng `password` | `username = "ADMIN"`<br>`password = "123456"` | Từ chối đăng nhập, tăng bộ đếm sai và báo `"Tên đăng nhập hoặc mật khẩu không chính xác."` | Pass |
| **TC_AUTH_07** | Login Admin | Kiểm tra biên số lần nhập sai = 4 lần liên tiếp (Chưa bị khóa) | Negative (BVA) | 1. Nhập sai mật khẩu của `"admin"` 4 lần liên tiếp<br>2. Kiểm tra trạng thái khóa | `username = "admin"`<br>`password = "wrong"` (x4 lần) | `isAccountLocked("admin") == false`, báo `"Tên đăng nhập hoặc mật khẩu không chính xác."` | Pass |
| **TC_AUTH_08** | Login Admin | Kiểm tra biên số lần nhập sai = 5 lần liên tiếp (Kích hoạt khóa 5 phút) | Negative (BVA) | 1. Nhập sai mật khẩu của `"admin"` lần thứ 5<br>2. Kiểm tra thông báo và trạng thái khóa | `username = "admin"`<br>`password = "wrong"` (x5 lần) | `isAccountLocked("admin") == true`, báo `"Tài khoản đã bị khóa tạm thời 5 phút do nhập sai mật khẩu liên tiếp 5 lần."` | Pass |
| **TC_AUTH_09** | Login Customer | Đăng nhập khách hàng thất bại khi tài khoản chưa kích hoạt OTP | Negative | 1. Mở `/customer/login`<br>2. Nhập email/mật khẩu tài khoản có `trangThai = false`<br>3. Bấm Đăng nhập | `username = "newuser@gmail.com"`<br>`password = "Pass@123"` | Không tạo phiên đăng nhập, báo lỗi `"Tài khoản, mật khẩu không chính xác hoặc chưa được kích hoạt OTP."` | Pass |

---

## 2. PHÂN HỆ ĐĂNG KÝ KHÁCH HÀNG (`RegisterController` & `KhachHangServiceImpl`)

| Test Case ID | Chức năng | Mô tả ca kiểm thử | Loại test (Pos/Neg) | Các bước thực hiện | Dữ liệu kiểm thử (Test Data) | Kết quả mong đợi | Trạng thái (Pass/Fail) |
| :---: | :---: | :--- | :---: | :--- | :--- | :--- | :---: |
| **TC_REG_01** | Register | Đăng ký tài khoản mới thành công với bộ dữ liệu hợp lệ | Positive | 1. Mở `/register`<br>2. Điền đầy đủ 5 trường hợp lệ<br>3. Tick chọn `dongYDieuKhoan`<br>4. Bấm Đăng ký | `tenKh = "Nguyễn Văn A"`<br>`soDienThoai = "0901234567"`<br>`email = "vana@gmail.com"`<br>`password = "Pass@123"`<br>`confirmPassword = "Pass@123"`<br>`dongYDieuKhoan = "on"` | Tạo khách hàng ở trạng thái chờ kích hoạt (`trangThai = false`), gửi OTP và chuyển hướng tới `/verify-otp?type=activation` | Pass |
| **TC_REG_02** | Register | Đăng ký thất bại khi bỏ trống Họ tên khách hàng (`tenKh`) | Negative (BVA) | 1. Mở `/register`<br>2. Bỏ trống `tenKh`, điền các trường còn lại<br>3. Bấm Đăng ký | `tenKh = ""`<br>`soDienThoai = "0901234567"`<br>`email = "vana@gmail.com"`<br>`password = "Pass@123"`<br>`confirmPassword = "Pass@123"` | Giữ lại form `/register`, báo lỗi `"Vui lòng điền đầy đủ thông tin vào tất cả các trường dữ liệu đăng ký."` | Pass |
| **TC_REG_03** | Register | Đăng ký thất bại khi `password` và `confirmPassword` không khớp | Negative | 1. Mở `/register`<br>2. Nhập `confirmPassword` khác `password`<br>3. Tick điều khoản và bấm Đăng ký | `tenKh = "Nguyễn Văn A"`<br>`soDienThoai = "0901234567"`<br>`email = "vana@gmail.com"`<br>`password = "Pass@123"`<br>`confirmPassword = "Pass@999"` | Báo lỗi `"Mật khẩu nhập lại không trùng khớp với mật khẩu ban đầu."`, bảo toàn dữ liệu đã nhập trên form | Pass |
| **TC_REG_04** | Register | Đăng ký thất bại khi không tick chọn đồng ý điều khoản (`dongYDieuKhoan = null`) | Negative | 1. Mở `/register`<br>2. Điền đủ 5 trường hợp lệ<br>3. Không tick checkbox điều khoản<br>4. Bấm Đăng ký | `dongYDieuKhoan = null` | Báo lỗi `"Bạn bắt buộc phải tick chọn đồng ý với điều khoản sử dụng hệ thống."` | Pass |
| **TC_REG_05** | Register | Đăng ký thất bại khi Số điện thoại hoặc Email đã tồn tại trong hệ thống | Negative | 1. Mở `/register`<br>2. Nhập `email` hoặc `soDienThoai` đã có trong DB<br>3. Tick điều khoản và bấm Đăng ký | `soDienThoai = "0988888888"` (đã tồn tại)<br>`email = "existing@gmail.com"` | Báo lỗi `"Đăng ký không thành công. Số điện thoại hoặc Email này đã tồn tại trong hệ thống."` | Pass |

---

## 3. PHÂN HỆ QUẢN TRỊ SẢN PHẨM - CRUD (`SanPhamController` & `SanPhamServiceImpl`)

| Test Case ID | Chức năng | Mô tả ca kiểm thử | Loại test (Pos/Neg) | Các bước thực hiện | Dữ liệu kiểm thử (Test Data) | Kết quả mong đợi | Trạng thái (Pass/Fail) |
| :---: | :---: | :--- | :---: | :--- | :--- | :--- | :---: |
| **TC_CRUD_01** | Create Product | Thêm mới sản phẩm thành công khi nhập đủ thông tin và chọn 1 kích cỡ (Biên tối thiểu = 1 size) | Positive (BVA) | 1. Mở `/admin/sanpham?action=create`<br>2. Nhập `tenSp`, chọn `maDm`<br>3. Tick chọn Size M và nhập giá `35000`<br>4. Bấm Lưu | `tenSp = "Trà Sữa Ô Long"`<br>`maDm = "DM01"`<br>`size_active_1 = "on"`<br>`size_price_1 = "35000"` | Lưu DB thành công, ghi nhật ký `THÊM_SẢN_PHẨM`, chuyển hướng `/admin/sanpham?msg=createsuccess` | Pass |
| **TC_CRUD_02** | Create Product | Thêm mới sản phẩm thất bại khi để trống Tên đồ uống (`tenSp`) | Negative (BVA) | 1. Mở `/admin/sanpham?action=create`<br>2. Để trống `tenSp`, chọn `maDm`<br>3. Bấm Lưu | `tenSp = ""`<br>`maDm = "DM01"` | Không lưu DB, hiển thị lỗi `"Vui lòng nhập đầy đủ Tên đồ uống và Nhóm danh mục!"` | Pass |
| **TC_CRUD_03** | Create Product | Thêm mới sản phẩm thất bại khi không chọn kích cỡ nào (Biên = 0 size) | Negative (BVA) | 1. Mở `/admin/sanpham?action=create`<br>2. Nhập `tenSp`, chọn `maDm`<br>3. Bỏ chọn toàn bộ kích cỡ<br>4. Bấm Lưu | `tenSp = "Trà Đào Cam Sả"`<br>`maDm = "DM02"`<br>`selectedSizes = []` | Không lưu DB, hiển thị lỗi `"Sản phẩm mới bắt buộc phải cấu hình tối thiểu một kích cỡ và giá bán đi kèm!"` | Pass |
| **TC_CRUD_04** | Update Product | Cập nhật sản phẩm thất bại khi tắt trạng thái "Mở bán" của toàn bộ kích cỡ | Negative (BVA) | 1. Mở `/admin/sanpham?action=edit&id=SP01`<br>2. Tắt nút gạt `size_status_*` của mọi size đã chọn<br>3. Bấm Cập nhật | `maSp = "SP01"`<br>Tất cả `size.isTrangThai() = false` | Chặn cập nhật, báo lỗi `"Lỗi cấu hình: Sản phẩm bắt buộc phải bật nút gạt 'Mở bán' cho ít nhất một mốc kích cỡ!"` | Pass |
| **TC_CRUD_05** | Delete Product | Xóa sản phẩm đã phát sinh đơn hàng $\rightarrow$ Tự động chuyển sang Xóa mềm (Soft Delete) | Positive | 1. Gửi yêu cầu `/admin/sanpham?action=delete&id=SP01` (SP01 đã có trong `CHI_TIET_DON_HANG`) | `id = "SP01"` (`hasOrders = true`) | Giữ bản ghi trong DB, cập nhật `trang_thai = 0`, chuyển hướng `/admin/sanpham?msg=softdeletesuccess` | Pass |
| **TC_CRUD_06** | Delete Product | Xóa sản phẩm mới tạo chưa từng giao dịch $\rightarrow$ Xóa cứng khỏi DB (Hard Delete) | Positive | 1. Gửi yêu cầu `/admin/sanpham?action=delete&id=SP99` (SP99 chưa có đơn hàng) | `id = "SP99"` (`hasOrders = false`) | Xóa bản ghi trong `SAN_PHAM_KICH_CO` và `SAN_PHAM`, chuyển hướng `/admin/sanpham?msg=harddeletesuccess` | Pass |


