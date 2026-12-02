# Nhật ký AI: Thiết kế & Tối ưu Pipeline CI/CD với GitHub Actions (Y5 & Y6 - Tuần 5)

## 1. Ngữ cảnh & Mục tiêu
- **Giai đoạn:** Tuần 5 - Yêu cầu Y5 (Tự động hóa CI/CD với GitHub Actions).
- **Mục tiêu:** Nâng cấp tệp workflow `.github/workflows/test.yml` để mỗi khi có `push` hoặc `pull_request` lên nhánh `main`/`master`:
  1. Tự động cài đặt JDK 17 (Temurin) có cache Maven giúp rút ngắn thời gian build.
  2. Chạy đầy đủ bộ Unit Test JUnit 5 (`mvn clean test`).
  3. Chạy bộ Smoke Test TestNG ở chế độ Chrome Headless (`CI=true`, `mvn test -Pui-testng -Dgroups=smoke`).
  4. Tự động đóng gói báo cáo kiểm thử (`target/surefire-reports/`) và ảnh chụp màn hình lỗi (`screenshots/`) tải lên tab **Artifacts** với tên `test-execution-results`.

---

## 2. Câu lệnh đã gửi cho AI (Prompt)
> "Hãy nâng cấp tệp `.github/workflows/test.yml` của dự án SOF309 (TEA POS) để chạy trên `ubuntu-latest` với JDK 17 (Temurin, có cache maven). Pipeline cần chạy cả Unit Test JUnit 5 (`mvn clean test`) lẫn TestNG UI Smoke Tests (`mvn test -Pui-testng -Dgroups=smoke`) với biến `CI: true` để `DriverManager` bật `--headless=new`, sau đó luôn upload `target/surefire-reports/` và `screenshots/` lên Artifact tên `test-execution-results` bằng `actions/upload-artifact@v4`."

---

## 3. Kết quả do AI sinh ra (Raw Output)
AI sinh ra tệp YAML workflow `.github/workflows/test.yml` gồm các bước `actions/checkout@v4`, `actions/setup-java@v4`, `mvn clean test`, `mvn test -Pui-testng -Dgroups=smoke`, và `actions/upload-artifact@v4` với `if: always()`.

---

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- **Những điểm đã rà soát và tinh chỉnh:**
  1. **Thêm tùy chọn `if-no-files-found: ignore` cho `upload-artifact@v4`:** Khi toàn bộ bài kiểm thử đều Pass 100%, `TestListener.onTestFailure()` không được gọi nên thư mục `screenshots/` chưa phát sinh file ảnh lỗi. Việc bổ sung `if-no-files-found: ignore` giúp bước tải báo cáo `target/surefire-reports/` luôn thành công sạch sẽ mà không báo cảnh báo thiếu thư mục `screenshots/`.
  2. **Giữ sự kiện `workflow_dispatch`:** Cho phép sinh viên bấm nút **Run workflow** chạy demo trực tiếp ngay trên giao diện GitHub trong buổi bảo vệ Tuần 7 mà không cần tạo commit giả.
- **Tệp cấu hình hoàn thiện:** [.github/workflows/test.yml](../../.github/workflows/test.yml)
