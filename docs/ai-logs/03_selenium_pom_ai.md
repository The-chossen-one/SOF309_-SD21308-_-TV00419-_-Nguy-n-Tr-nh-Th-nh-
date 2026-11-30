# Nhật ký AI: Thiết kế Selenium Page Object Model (POM) & TestNG Framework (Y4)

## 1. Ngữ cảnh & Mục tiêu
- **Giai đoạn:** Tuần 3 & Tuần 4 - Yêu cầu Y4 (Selenium POM cơ bản & TestNG nâng cao).
- **Mục tiêu:**
  - Phân tách chuẩn kiến trúc Page Object Model (POM): thư mục `ui/pages/` chỉ quản lý Locator và thao tác DOM bằng `WebDriverWait`; thư mục `ui/tests/` chỉ chứa kịch bản và Assertion.
  - Nâng cấp sang TestNG Framework gồm: phân nhóm `groups = {"smoke", "regression"}`, ràng buộc thứ tự `dependsOnMethods`, kiểm thử lặp `@DataProvider`, tự động chụp ảnh màn hình lỗi bằng `ITestListener` (`TestListener`) và cấu hình `testng.xml`.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Dựa trên mã nguồn giao diện JSP thực tế của dự án TEA POS (`login_admin.jsp`, `register.jsp`, `san_pham.jsp`, `sanpham-form.jsp`), hãy xây dựng bộ kiểm thử Selenium 4 kết hợp TestNG 7.10.2 theo mô hình Page Object Model (POM) trong `src/test/java/com/poly/sof309/ui/`:
> 1. `DriverManager.java`: quản lý ChromeDriver bằng ThreadLocal, hỗ trợ `--headless=new` trên CI và kiểm tra kết nối cổng `localhost:8080`.
> 2. `TestListener.java` (`implements ITestListener`): chụp ảnh màn hình bằng `TakesScreenshot` lưu vào `screenshots/` khi có test fail.
> 3. Các Page Classes (`LoginPage`, `RegisterPage`, `ProductPage`) sử dụng `WebDriverWait`, tuyệt đối không dùng `Thread.sleep()`.
> 4. Các Test Classes (`LoginTest`, `RegisterTest`, `CrudProductTest`) dùng `@DataProvider`, `groups = smoke/regression`, `dependsOnMethods` và file điều phối `testng.xml`."

---

## 3. Kết quả do AI sinh ra (Raw Output)
AI đã sinh ra bộ khung gồm `DriverManager.java`, `TestListener.java`, 3 class Page Object (`LoginPage`, `RegisterPage`, `ProductPage`), 3 class TestNG (`LoginTest`, `RegisterTest`, `CrudProductTest`) và `testng.xml`.

---

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Những điểm đã rà soát và tinh chỉnh cho khớp 100% với dự án TEA POS:**
  1. **Khớp chính xác Locator trong JSP thật:** Trong template mẫu ban đầu của môn học, `LoginPage` dùng `By.id("username")` và `By.id("error-message")`. Khi đối chiếu trực tiếp với `login_admin.jsp` của TEA POS, ô nhập chỉ có thuộc tính `name="username"`, `name="password"` (không có `id`) và thông báo lỗi hiển thị qua thư viện **SweetAlert2** (`.swal2-html-container`). Toàn bộ Locator đã được sửa lại theo đúng DOM thực tế.
  2. **Tách biệt cấu hình Surefire cho JUnit 5 và TestNG trong `pom.xml`:** Khi thêm `org.testng:testng` vào dự án đã có `junit-jupiter`, Maven Surefire có thể chỉ chạy TestNG và bỏ qua 46 bài Unit Test JUnit 5 của Tuần 2. Đã cấu hình rõ `surefire-junit-platform` cho lệnh mặc định `mvn clean test` và tạo profile `ui-testng` (`mvn test -Pui-testng`) chạy `testng.xml` với `surefire-testng`.
  3. **Tránh phụ thuộc thư viện thừa:** Trong `TestListener`, thay vì thêm `commons-io` cho `FileUtils.copyFile`, đã sử dụng `java.nio.file.Files.copy` có sẵn trong Java 17.
- **Mã nguồn hoàn thiện:**
  - [pom.xml](../../pom.xml) & [testng.xml](../../testng.xml)
  - [DriverManager.java](../../src/test/java/com/poly/sof309/ui/utils/DriverManager.java) & [TestListener.java](../../src/test/java/com/poly/sof309/ui/utils/TestListener.java)
  - [LoginPage.java](../../src/test/java/com/poly/sof309/ui/pages/LoginPage.java), [RegisterPage.java](../../src/test/java/com/poly/sof309/ui/pages/RegisterPage.java), [ProductPage.java](../../src/test/java/com/poly/sof309/ui/pages/ProductPage.java)
  - [LoginTest.java](../../src/test/java/com/poly/sof309/ui/tests/LoginTest.java), [RegisterTest.java](../../src/test/java/com/poly/sof309/ui/tests/RegisterTest.java), [CrudProductTest.java](../../src/test/java/com/poly/sof309/ui/tests/CrudProductTest.java)
