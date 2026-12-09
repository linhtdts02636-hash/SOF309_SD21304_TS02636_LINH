# Nhật ký AI: Viết workflow CI/CD (GitHub Actions)

## 1. Ngữ cảnh & Mục tiêu
- W5: cấu hình GitHub Actions để chạy kiểm thử tự động, upload báo cáo và ảnh chụp khi lỗi.
- Phạm vi đã chọn: full UI smoke, dùng TestNG group `smoke`; controller test vẫn chạy.
- Nhánh kích hoạt: `dev` và `main`.
- Cách đưa thay đổi lên `dev`: merge `feature/local-setup` vào `dev` và push.
- Ràng buộc: repo public, tuyệt đối không ghi giá trị secret vào log hoặc commit.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> great. lets do w5. record from now ownwards. produce me a plan and ask questions if you want clarity

> tell me how to do 4?

> for the test yaml, can i just install github actions and not have to touch github?

> can you do option B then

> go on

> 1. B

## 3. Kết quả do AI sinh ra (Raw Output)
- Cài GitHub CLI `2.106.1` bằng `winget`.
- Xác thực `gh` bằng credential có sẵn của Git cho tài khoản `linhtdts02636-hash`.
- Thêm 8 repository secrets bằng `gh secret set` (không ghi giá trị):
  - `DB_URL`
  - `DB_USER`
  - `DB_PASSWORD`
  - `FIREBASE_SERVICE_ACCOUNT_JSON_BASE64`
  - `CA_TRUSTSTORE_BASE64`
  - `FIREBASE_WEB_CONFIG_JS_BASE64`
  - `UI_ADMIN_EMAIL`
  - `UI_ADMIN_PASSWORD`
- Xác minh bằng `gh secret list`: cả 8 secret đã tồn tại.
- Tạo `backend/testng-smoke.xml`: chỉ chạy group `smoke`, có `TestListener`.
- Cập nhật `.github/workflows/test.yml`:
  - trigger `push`/`pull_request` trên `dev`, `main`; có `workflow_dispatch`.
  - cài Tomcat 11.0.29, giải mã secret thành file cấu hình.
  - chạy frontend tĩnh và backend Cargo/Tomcat.
  - chạy `mvn -f backend/pom.xml -Dsurefire.suiteXmlFiles=testng-smoke.xml clean test`.
  - kiểm tra `skipped="0"` trong `testng-results.xml`.
  - upload artifact `test-execution-results` gồm báo cáo, screenshot và log.
- Lần chạy local đầu tiên bị skip 1 test do `BaseTest.httpOk` chỉ chờ backend 2 giây.
- Đã tăng timeout lên 5 giây và thử lại 3 lần trong `BaseTest`.
- Kiểm thử local cuối với `CI=true`: Maven exit `0`; TestNG smoke `total=2, passed=2, failed=0, skipped=0`; 9 lớp controller test chạy lại, không có failure.
- Đã commit local Week 5 trên `feature/local-setup`; chưa push.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
- Sinh viên duyệt kế hoạch, chọn full UI smoke, chọn trigger `dev`/`main`, và đồng ý merge/push lên `dev`.
- Secret được đặt ở repository level để workflow đọc bằng `${{ secrets.* }}` mà không cần commit file cấu hình.
- Sinh viên yêu cầu chạy lại local trước khi push; AI sửa readiness check để tránh skip do backend chậm.

## 5. Trạng thái & bước tiếp theo
- Secrets CI, workflow, smoke suite và readiness fix đã sẵn sàng; smoke test local pass.
- Bước tiếp theo: commit/push `feature/local-setup`, fast-forward `dev`, chạy CI và ghi lại link/artifact.
