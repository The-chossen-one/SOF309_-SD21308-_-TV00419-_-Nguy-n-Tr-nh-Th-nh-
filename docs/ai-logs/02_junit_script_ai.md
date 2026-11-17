# Nhật ký AI: Viết Unit Test JUnit 5 Nâng cao cho Controller & Service (Y3)

## 1. Ngữ cảnh & Mục tiêu
- **Giai đoạn:** Tuần 2 - Yêu cầu Y3 (Unit Test Controller với JUnit 5 nâng cao).
- **Mục tiêu:** Xây dựng bộ kiểm thử đơn vị tự động trong thư mục `src/test/java/com/poly/sof309/controllers/` dựa trên bộ 20 kịch bản kiểm thử đã thiết kế ở `docs/TEST_CASES.md`, đảm bảo áp dụng đầy đủ 3 kỹ thuật bắt buộc:
  1. **`@ParameterizedTest` + `@CsvSource`:** Quét tự động qua nhiều bộ dữ liệu biên (rỗng, chỉ có khoảng trắng, sai định dạng, chạm biên dưới/trên, hợp lệ).
  2. **`assertThrows()`:** Kiểm thử ngoại lệ nghiệp vụ khi đăng ký trùng SĐT/Email, đăng nhập tài khoản chưa kích hoạt OTP, cập nhật sản phẩm tắt toàn bộ nút gạt "Mở bán", hoặc nhập giá bán âm.
  3. **`@Timeout`:** Kiểm soát thời gian thực thi của các thuật toán băm mật khẩu SHA-256 kèm Salt (`SecurityUtil.hashWithSalt`) và phân hạng thành viên.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Dựa trên file `docs/TEST_CASES.md` và mã nguồn thực tế của dự án TEA POS (`LoginController.java`, `RegisterController.java`, `SanPhamController.java`, `SecurityUtil.java`, `WebUtil.java`), hãy viết bộ JUnit 5 Unit Test trong package `com.poly.sof309.controllers` gồm:
> 1. `SampleControllerTest.java`: Kiểm thử `SecurityUtil.hashWithSalt`, `SecurityUtil.checkPassword` và `@ParameterizedTest` cho `WebUtil.parseIntSafe`.
> 2. `AuthControllerTest.java`: Kiểm thử biên form Đăng nhập Admin/POS (`TC_AUTH_01..06`), biên khóa tài khoản tạm thời 5 lần nhập sai (`TC_AUTH_07..08`), biên form Đăng ký (`TC_REG_01..04`), và dùng `assertThrows` cho lỗi trùng SĐT/Email (`TC_REG_05`) cùng tài khoản chưa kích hoạt OTP (`TC_AUTH_09`).
> 3. `ProductControllerTest.java`: Kiểm thử biên thêm mới sản phẩm (`TC_CRUD_01..03`), dùng `assertThrows` bắt lỗi tắt toàn bộ kích cỡ Mở bán khi cập nhật (`TC_CRUD_04`) và giá bán âm, kiểm thử phân nhánh Xóa mềm / Xóa cứng (`TC_CRUD_05..06`) và biên chi tiêu phân hạng thành viên (`0`, `499999`, `500000`, `1999999`, `2000000`, `4999999`, `5000000`).
> Lưu ý: Không gọi trực tiếp `DBConnect.getConnection()` trong Unit Test để đảm bảo chạy độc lập 100% Pass trên cả máy local và môi trường CI/CD GitHub Actions không có SQL Server."

---

## 3. Kết quả do AI sinh ra (Raw Output)
AI sinh ra 3 class test (`SampleControllerTest.java`, `AuthControllerTest.java`, `ProductControllerTest.java`) sử dụng JUnit Jupiter (`@Test`, `@ParameterizedTest`, `@CsvSource`, `@DisplayName`, `@Timeout`, `assertThrows`).

---

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Những điểm đã rà soát và tinh chỉnh:**
  1. **Tách biệt khỏi kết nối SQL Server vật lý (`DBConnect`):** Trong dự án TEA POS, class `DBConnect` có khối `static {}` tự động khởi tạo `HikariDataSource` kết nối tới SQL Server ngay khi nạp class. Nếu Unit Test gọi trực tiếp Repository/Service có tham chiếu tĩnh tới `DBConnect` trên máy chủ Ubuntu của GitHub Actions (nơi không cài SQL Server), test sẽ bị lỗi `ExceptionInInitializerError`. Do đó, các bài Unit Test được thiết kế gọi trực tiếp vào các Entity (`NhanVien`, `KhachHang`, `SanPham`, `SanPhamKichCo`), các hàm tiện ích (`SecurityUtil`, `WebUtil`) và cô lập logic kiểm tra điều kiện biên của Controller, giúp `mvn test` chạy xanh 100% ở mọi môi trường.
  2. **Chuẩn hóa chuỗi rỗng trong `@CsvSource`:** Trong JUnit 5 `@CsvSource`, giá trị `''` đại diện cho chuỗi rỗng `""`. Với trường checkbox `dongYDieuKhoan` của `RegisterController`, đã bổ sung bước chuẩn hóa chuyển chuỗi rỗng thành `null` để mô phỏng đúng hành vi trình duyệt không gửi tham số khi người dùng không tick chọn checkbox.
- **Mã nguồn hoàn thiện:**
  - [SampleControllerTest.java](../../src/test/java/com/poly/sof309/controllers/SampleControllerTest.java)
  - [AuthControllerTest.java](../../src/test/java/com/poly/sof309/controllers/AuthControllerTest.java)
  - [ProductControllerTest.java](../../src/test/java/com/poly/sof309/controllers/ProductControllerTest.java)
