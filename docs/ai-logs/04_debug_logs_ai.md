# Nhật ký AI: Phân tích Stack Trace & Debug lỗi Kiểm thử (Y6 - Tuần 5)

## 1. Ngữ cảnh & Mục tiêu
- **Giai đoạn:** Tuần 5 - Yêu cầu Y5 & Y6 (Debug các lỗi phát sinh trong quá trình tích hợp Web TEA POS, chạy Unit Test JUnit 5, Selenium POM và CI/CD GitHub Actions).
- **Mục tiêu:** Ghi lại các lỗi thực tế đã gặp (kèm nguyên nhân gốc rễ, phân tích từ AI và giải pháp khắc phục triệt để).

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Trong quá trình tích hợp dự án TEA POS (Java 17, Jakarta Servlet/JSP, SQL Server) vào khung kiểm thử SOF309 (JUnit 5 + Selenium 4 + TestNG + GitHub Actions), tôi gặp 3 vấn đề kỹ thuật sau:
> 1. Khi Unit Test gọi lớp Service có tham chiếu tĩnh tới `DBConnect`, trên môi trường CI Ubuntu không có SQL Server sẽ ném `ExceptionInInitializerError`.
> 2. Khi thêm `org.testng:testng` vào `pom.xml` đã có sẵn `junit-jupiter`, `maven-surefire-plugin` chỉ chạy TestNG và bỏ qua 46 bài Unit Test JUnit 5.
> 3. Khi chạy Selenium trên `login_admin.jsp` và `register.jsp`, lỗi không hiển thị ở thẻ `#error-message` cố định mà bật popup SweetAlert2 động, dễ gây `NoSuchElementException` hoặc `TimeoutException`.
> Hãy phân tích nguyên nhân gốc rễ của từng lỗi và đề xuất cách sửa gọn nhất, không làm yếu bộ kiểm thử."

---

## 3. Kết quả do AI sinh ra (Raw Output)
AI đã phân tích nguyên nhân và đề xuất 3 hướng xử lý:
1. **Lỗi `ExceptionInInitializerError` từ `DBConnect`:** Do khối `static {}` của `DBConnect.java` khởi tạo ngay `HikariDataSource` kết nối tới SQL Server. Cần cô lập Unit Test khỏi tầng JDBC vật lý bằng cách kiểm thử trực tiếp Entity, `SecurityUtil`, `WebUtil` và quy tắc validation của Controller.
2. **Xung đột Provider của Maven Surefire (JUnit 5 vs TestNG):** Surefire 3.2.5 khi phát hiện `testng` trên classpath mặc định ưu tiên nạp `surefire-testng`. Cần cấu hình tường minh `surefire-junit-platform` cho execution mặc định (`mvn clean test`) và tách `surefire-testng` vào Maven Profile `ui-testng` (`mvn test -Pui-testng`).
3. **Lỗi `NoSuchElementException` / `TimeoutException` trên Popup SweetAlert2:** Thay vì `driver.findElement(...)` tức thời hoặc `Thread.sleep()`, sử dụng `WebDriverWait` kết hợp `ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".swal2-html-container"))` và `ExpectedConditions.elementToBeClickable(...)`.

---

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Biện pháp đã áp dụng thực tế trong mã nguồn:**
  1. Đã cô lập `AuthControllerTest.java` và `ProductControllerTest.java` khỏi kết nối SQL Server vật lý -> Toàn bộ 46 ca Unit Test chạy xanh 100% trên GitHub Actions Ubuntu (`Run 44153911785` và `Run 46334049615`).
  2. Đã cấu hình tách bạch `surefire-junit-platform` (mặc định) và profile `ui-testng` trong [pom.xml](../../pom.xml).
  3. Đã áp dụng `WebDriverWait` (timeout 10 giây) cho toàn bộ các phần tử DOM và popup `.swal2-html-container` trong [LoginPage.java](../../src/test/java/com/poly/sof309/ui/pages/LoginPage.java), [RegisterPage.java](../../src/test/java/com/poly/sof309/ui/pages/RegisterPage.java), [ProductPage.java](../../src/test/java/com/poly/sof309/ui/pages/ProductPage.java), đồng thời thêm cơ chế kiểm tra `DriverManager.isServerReachable("localhost", 8080, 1500)` kết hợp `SkipException` để bộ UI test không làm lỗi pipeline CI khi chưa khởi động Tomcat.
