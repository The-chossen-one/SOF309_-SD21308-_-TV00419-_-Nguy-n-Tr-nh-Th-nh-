# KẾ HOẠCH KIỂM THỬ (TEST PLAN)

* **Dự án:** TEA POS - Hệ Thống Quản Lý Quán Trà Sữa & Cafe
* **Mã môn học:** SOF309 - Kiểm thử nâng cao cùng AI

---

## 1. MỤC TIÊU KIỂM THỬ
* **Kiểm thử đơn vị (Unit Test - Y3):** Kiểm thử tự động bằng **JUnit 5** cho tầng Controller/Service/Util của hệ thống TEA POS, áp dụng `@ParameterizedTest` + `@CsvSource` (kiểm tra giá trị biên và phân vùng tương đương trên form), `assertThrows()` (kiểm thử ngoại lệ nghiệp vụ) và `@Timeout` (kiểm soát thời gian phản hồi).
* **Kiểm thử giao diện tự động (UI Automation Test - Y4):** Xây dựng khung kiểm thử **Selenium WebDriver 4** theo mô hình **Page Object Model (POM)** (`LoginPage`, `RegisterPage`, `ProductPage`), quản lý bất đồng bộ bằng `WebDriverWait`, phân nhóm test (`smoke`, `regression`), chạy Data-Driven và tự động chụp ảnh màn hình khi lỗi.
* **Tích hợp liên tục (CI/CD - Y5):** Tự động hóa việc thực thi bộ kiểm thử trên môi trường Ubuntu (Chrome Headless) thông qua **GitHub Actions** mỗi khi có sự kiện `push` hoặc `pull_request`, tự động đóng gói báo cáo Surefire lên Artifacts.

## 2. PHẠM VI KIỂM THỬ (TEST SCOPE)
* **Trong phạm vi (In-Scope):**
  1. **Phân hệ Xác thực (`auth`):**
     * Đăng nhập Nhân viên/Admin (`/login`) và Khách hàng (`/customer/login`): Kiểm tra dữ liệu trống, phân biệt chữ hoa/thường, cơ chế khóa tài khoản 5 phút sau 5 lần đăng nhập sai liên tiếp, và phân quyền chuyển hướng (`/admin/dashboard`, `/pos`, `/home`).
     * Đăng ký Khách hàng (`/register`): Kiểm tra các trường bắt buộc, đối chiếu `password` và `confirmPassword`, bắt buộc tick điều khoản sử dụng, kiểm tra trùng SĐT/Email và luồng sinh mã OTP kích hoạt.
  2. **Phân hệ Quản trị Sản phẩm (`admin/sanpham` - CRUD):**
     * Hiển thị danh sách sản phẩm (`action=list`).
     * Thêm mới sản phẩm (`action=create`): Kiểm tra bắt buộc Tên sản phẩm, Danh mục và cấu hình ít nhất 1 kích cỡ kèm giá bán.
     * Cập nhật sản phẩm (`action=edit`): Kiểm tra thông tin bắt buộc và chốt chặn bắt buộc bật trạng thái "Mở bán" cho ít nhất 1 kích cỡ.
     * Xóa sản phẩm (`action=delete`): Kiểm tra phân nhánh Xóa mềm (Soft Delete khi đã có đơn hàng) và Xóa cứng (Hard Delete khi chưa có giao dịch).
* **Ngoài phạm vi (Out-of-Scope):**
  * Kiểm thử tải và hiệu năng chịu tải cao (Load / Stress Testing).
  * Kiểm thử cổng thanh toán ngân hàng bên thứ ba (Webhook SePay thực tế).

## 3. PHƯƠNG PHÁP & KỸ THUẬT KIỂM THỬ
* **Phân vùng tương đương (Equivalence Partitioning - EP):** Chia dữ liệu đầu vào (tài khoản, mật khẩu, SĐT, email, giá bán kích cỡ) thành các miền hợp lệ và không hợp lệ.
* **Phân tích giá trị biên (Boundary Value Analysis - BVA):** Tập trung kiểm thử tại các mốc biên: chuỗi rỗng (`""`), chuỗi chỉ có khoảng trắng (`"   "`), số lần đăng nhập sai liên tiếp (`4 lần` chưa khóa, `5 lần` bị khóa, `6 lần` đang bị khóa), số lượng kích cỡ sản phẩm được chọn (`0 kích cỡ` báo lỗi, `1 kích cỡ` hợp lệ), và các mốc tổng chi tiêu xét hạng thành viên (`0`, `499999`, `500000`, `1999999`, `2000000`, `4999999`, `5000000`).

## 4. TIÊU CHÍ HOÀN THÀNH (EXIT CRITERIA)
* Hoàn thành đặc tả `SPECIFICATIONS.md`, `TEST_PLAN.md` và tối thiểu 20 kịch bản trong `TEST_CASES.md`.
* 100% các bài kiểm thử Unit Test JUnit 5 và kịch bản Selenium thực thi đạt trạng thái **Pass** (`BUILD SUCCESS`).
* Pipeline trên tab **GitHub Actions** hiển thị trạng thái **Xanh (Success)** và tải lên đầy đủ báo cáo kiểm thử.
* Đầy đủ nhật ký minh chứng tương tác AI trong thư mục `docs/ai-logs/`.
