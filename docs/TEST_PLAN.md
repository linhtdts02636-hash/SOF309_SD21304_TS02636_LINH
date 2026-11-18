# KẾ HOẠCH KIỂM THỬ (TEST PLAN)

## 1. Thông tin tài liệu

- **Dự án:** DevClimb (legacy)
- **Tài liệu:** Kế hoạch kiểm thử (bản nháp)
- **Phiên bản:** 0.1
- **Mục đích:** Phục vụ hoạt động kiểm thử trong phạm vi SOF309 (theo nội dung bên dưới)
- **Hệ điều hành kiểm thử (máy khách):** Windows 11

> Lưu ý: Không ghi nhận thông tin cá nhân/sinh viên trong tài liệu này.

## 2. Giới thiệu

Kế hoạch kiểm thử này mô tả chiến lược, phạm vi, môi trường, nguồn lực, lịch trình, rủi ro và tiêu chí hoàn thành cho việc kiểm thử các chức năng ưu tiên của ứng dụng web DevClimb. Trọng tâm kiểm thử gồm Xác thực (Auth), Puzzle API và các thao tác CRUD của Admin, với kiểm thử được thực hiện trên cả UI và API khi phù hợp.

## 3. Mục tiêu kiểm thử

- Xác minh các chức năng ưu tiên hoạt động đúng theo hành vi mong đợi và tài liệu dự án.
- Phát hiện lỗi chức năng sớm tại các khu vực ưu tiên (Auth, Puzzle API, CRUD Admin).
- Cung cấp mức độ bao phủ kiểm thử có cấu trúc thông qua các kịch bản tích cực, tiêu cực và biên (khi phù hợp).
- Hoàn thiện tài liệu kiểm thử (Kế hoạch kiểm thử, Test Case) để hỗ trợ thực thi và báo cáo kết quả.

## 4. Phạm vi kiểm thử

### 4.1 Trong phạm vi (In-scope)

Kiểm thử tập trung vào các khu vực ưu tiên sau:

1. **Xác thực (Auth)**
   - Luồng truy cập/xác thực người dùng do ứng dụng cung cấp (UI và/hoặc API khi phù hợp).
   - Kiểm tra đăng nhập/truy cập thành công và xử lý khi thông tin xác thực/sai định dạng/bị thiếu.
   - Hành vi phiên làm việc/quyền truy cập liên quan đến người dùng đã xác thực và quản trị viên (khi phù hợp).

2. **Puzzle API**
   - Các endpoint/hành vi API liên quan đến truy xuất/tương tác puzzle mà ứng dụng sử dụng.
   - Kiểm tra request/response, mã trạng thái/thông điệp, và tính đúng đắn dữ liệu trong các kịch bản được hỗ trợ.
   - Xử lý lỗi đối với request/tham số không hợp lệ hoặc tài nguyên không khả dụng (khi phù hợp).

3. **CRUD Admin (UI và API)**
   - Các thao tác Tạo, Đọc, Cập nhật, Xóa (CRUD) dành cho Admin đối với các thực thể/chức năng quản trị trong phạm vi.
   - Kiểm thử trên **cả UI và API** khi được hỗ trợ:
     - **UI:** biểu mẫu/nhập liệu, luồng gửi dữ liệu, cập nhật danh sách/chi tiết, xác nhận/thông báo.
     - **API:** hành vi endpoint, payload/response, phản ánh dữ liệu sau thao tác, và phản hồi lỗi.
   - Kỳ vọng về kiểm soát truy cập cho thao tác chỉ dành cho Admin (khi phù hợp).

### 4.2 Ngoài phạm vi (Out-of-scope)

- Kiểm thử hiệu năng/tải/chịu tải (Performance/Load/Stress).
- Kiểm thử bảo mật chuyên sâu (pentest, quét lỗ hổng ngoài kiểm tra truy cập/validation cơ bản).
- Kiểm thử tương thích ngoài môi trường đã xác định (trừ khi bổ sung sau).
- Các module/chức năng không ưu tiên, không nằm trong danh sách in-scope (ví dụ các luồng team/contest/announcement khác) trừ khi cần để hỗ trợ kiểm thử in-scope.
- Kiểm thử nội bộ của dịch vụ bên thứ ba (Firebase, Judge0, Cloudflare R2, Aiven/MySQL) ngoài tác động tích hợp quan sát được từ ứng dụng.

## 5. Hạng mục kiểm thử (Test Items)

| Khu vực         | Trọng tâm kiểm thử                                                                                                 | Giao diện                    |
| --------------- | ------------------------------------------------------------------------------------------------------------------ | ---------------------------- |
| Xác thực (Auth) | Luồng đăng nhập/truy cập, xác thực thông tin, kết quả phiên/quyền truy cập cơ bản                                  | UI và/hoặc API (khi phù hợp) |
| Puzzle API      | Hành vi endpoint liên quan puzzle, kiểm tra dữ liệu/response, xử lý lỗi                                            | API                          |
| CRUD Admin      | Thao tác Tạo/Đọc/Cập nhật/Xóa cho thực thể quản trị trong phạm vi, kiểm tra quyền truy cập, tính nhất quán dữ liệu | UI và API                    |

> Các endpoint/trang/thực thể cụ thể sẽ được xác định chi tiết trong `docs/TEST_CASES.md` dựa trên chức năng hiện có và tài liệu của dự án.

## 6. Phương pháp tiếp cận kiểm thử

### 6.1 Mức độ và loại kiểm thử

- **Kiểm thử chức năng (Functional Testing):** Xác minh hành vi mong đợi của các chức năng trong phạm vi.
- **Kiểm thử giao diện người dùng (UI Testing):** Kiểm tra luồng thao tác, nhập liệu, điều hướng và kết quả hiển thị cho Auth/Admin (khi phù hợp).
- **Kiểm thử API (API Testing):** Kiểm tra request/response, mã trạng thái/thông điệp, và tác động dữ liệu của Puzzle API và CRUD Admin.
- **Kiểm thử tích cực/tiêu cực (Positive/Negative):** Đảm bảo xử lý đúng với dữ liệu hợp lệ và xử lý phù hợp với dữ liệu không hợp lệ/thiếu/không có quyền.
- **Kiểm thử Smoke/Regression (trọng tâm):** Kiểm tra nhanh và kiểm tra hồi quy có chọn lọc cho các luồng cốt lõi Auth, Puzzle API, CRUD Admin trong 4 tuần.

### 6.2 Kỹ thuật thiết kế kiểm thử

- Phân vùng tương đương (Equivalence Partitioning) và phân tích giá trị biên (Boundary Value Analysis) khi có ràng buộc đầu vào.
- Kiểm thử theo kịch bản (Scenario-based testing) cho các luồng kiểm tra tính nhất quán UI-API (đặc biệt với CRUD Admin).
- Dự đoán lỗi (Error guessing) cho các điểm rủi ro tích hợp/cấu hình, đặc biệt liên quan phụ thuộc bên ngoài.

### 6.3 Dữ liệu kiểm thử

- **Tài khoản Admin (được cung cấp):** `Admin@Account` (tên/email theo thông tin cung cấp) / `123456`
- Dữ liệu kiểm thử bổ sung (người dùng/thực thể/puzzle/bản ghi) sẽ được chuẩn bị hoặc lựa chọn từ dữ liệu có sẵn trong môi trường khi cần.
- Chỉ ghi nhận các định danh cần thiết cho kiểm thử; hạn chế đưa thông tin nhạy cảm vào tài liệu.

## 7. Môi trường kiểm thử

### 7.1 Môi trường (theo tài liệu dự án)

- **Hệ điều hành máy khách:** Windows 11
- **Thiết lập ứng dụng:** Môi trường local theo tài liệu của repository (README/hướng dẫn thiết lập local), bao gồm:
  - **Backend:** Chạy cục bộ bằng Java/Maven (ví dụ Tomcat qua Maven Cargo trên cổng 8080 theo tài liệu)
  - **Frontend:** Phục vụ từ thư mục gốc repository trên cổng 5500 và truy cập qua URL/path localhost theo tài liệu
  - **API base/cấu hình:** Theo các file cấu hình frontend của dự án như tài liệu hướng dẫn
- **Trình duyệt:** Kiểm thử chính trên trình duyệt khả dụng trong môi trường Windows 11 (ghi nhận chi tiết khi thực thi nếu cần).

### 7.2 Phụ thuộc / Tích hợp

Ứng dụng phụ thuộc các dịch vụ/tích hợp bên ngoài (theo tài liệu), có thể bao gồm:

- Firebase Authentication
- Judge0 CE (thực thi mã)
- Cloudflare R2 (lưu trữ)
- Cơ sở dữ liệu MySQL (ví dụ Aiven-hosted theo thiết lập dự án)

Tính sẵn sàng và cấu hình đúng của các phụ thuộc này là điều kiện cần để kiểm thử end-to-end có ý nghĩa ở các khu vực bị ảnh hưởng.

## 8. Tiêu chí bắt đầu và kết thúc kiểm thử

### 8.1 Tiêu chí bắt đầu (Entry Criteria)

- Môi trường kiểm thử được thiết lập theo tài liệu dự án và có thể truy cập.
- Các cấu hình/bí mật cần thiết và phụ thuộc dịch vụ cho phạm vi in-scope đã sẵn sàng (hoặc các hạn chế được ghi nhận).
- Tài liệu kế hoạch/test case (bản nháp hoặc baseline) đã sẵn sàng để thực thi.
- Tài khoản và dữ liệu kiểm thử cần thiết đã sẵn sàng.

### 8.2 Tiêu chí kết thúc (Exit Criteria)

- **>= 95%** số test case đã thực thi đạt trạng thái Pass.
- **Không còn lỗi mức nghiêm trọng (severe defects)** mở trong phạm vi in-scope.
- Kết quả thực thi kiểm thử và các vấn đề/hạn chế đã biết được ghi nhận.
- Các hoạt động kiểm thử trong kế hoạch 4 tuần được hoàn thành hoặc hoãn có lý do được ghi nhận.

## 9. Tiêu chí tạm dừng và tiếp tục kiểm thử

### 9.1 Tiêu chí tạm dừng (Suspension Criteria)

Việc kiểm thử có thể tạm dừng khi:

- Môi trường/phụ thuộc bên ngoài gặp sự cố nghiêm trọng khiến không thể thực thi test in-scope (ví dụ backend không khả dụng, lỗi DB/auth/dịch vụ bên ngoài).
- Lỗi chặn (blocking defects) ngăn cản việc kiểm thử các luồng cốt lõi.
- Thiếu tài khoản/cấu hình/dữ liệu kiểm thử cần thiết.

### 9.2 Tiêu chí tiếp tục (Resumption Criteria)

Việc kiểm thử được tiếp tục khi:

- Sự cố chặn đã được khắc phục hoặc có phương án thay thế/điều chỉnh phạm vi kiểm thử phù hợp.
- Môi trường, phụ thuộc và dữ liệu kiểm thử được khôi phục và xác nhận sẵn sàng.

## 10. Rủi ro và biện pháp giảm thiểu

| Rủi ro                                                                                        | Ảnh hưởng                                        | Khả năng xảy ra    | Biện pháp giảm thiểu                                                                                                                                |
| --------------------------------------------------------------------------------------------- | ------------------------------------------------ | ------------------ | --------------------------------------------------------------------------------------------------------------------------------------------------- |
| Phụ thuộc/dịch vụ bên ngoài không ổn định hoặc không khả dụng (Firebase, Judge0, R2, DB/mạng) | Chặn hoặc làm sai lệch kết quả thực thi kiểm thử | Trung bình đến Cao | Kiểm tra tình trạng phụ thuộc trước khi chạy test; ghi nhận sự cố; thử lại khi ổn định; tách kiểm thử API/UI khi có thể; ghi rõ giả định môi trường |
| Sai lệch cấu hình/bí mật trong thiết lập local                                                | Lỗi khởi động môi trường hoặc lỗi chức năng      | Trung bình         | Tuân thủ hướng dẫn thiết lập tài liệu; kiểm tra cấu hình sớm; ghi nhận vấn đề thiết lập                                                             |
| Ảnh hưởng dữ liệu dùng chung/từ xa (nếu dùng DB/dịch vụ chung)                                | Dữ liệu/kết quả kiểm thử không nhất quán         | Trung bình         | Sử dụng dữ liệu kiểm thử kiểm soát khi có thể; ghi nhận thay đổi dữ liệu; tránh thao tác phá hủy ngoài phạm vi thống nhất                           |
| Chưa rõ chi tiết thực thể/endpoint CRUD trong phạm vi                                         | Thiếu bao phủ hoặc phải chỉnh sửa lại test case  | Trung bình         | Chốt thực thể/endpoint mục tiêu trong giai đoạn thiết kế test case dựa trên chức năng hiện có và tài liệu                                           |
| Hạn chế thời gian trong lịch 4 tuần                                                           | Giảm độ sâu bao phủ kiểm thử                     | Trung bình         | Ưu tiên Auth, Puzzle API, CRUD Admin; tập trung kịch bản giá trị cao và theo rủi ro                                                                 |

## 11. Sản phẩm bàn giao (Deliverables)

- `docs/TEST_PLAN.md` (tài liệu này)
- `docs/TEST_CASES.md` (bộ test case chi tiết cho phạm vi in-scope)
- `docs/ai-logs/01_test_design_ai.md` và các nhật ký AI liên quan (khi áp dụng theo quy trình)
- Biên bản/kết quả thực thi kiểm thử và ghi nhận lỗi/vấn đề (theo công cụ/định dạng sử dụng trong quá trình thực thi)

## 12. Lịch trình (4 tuần)

| Tuần   | Trọng tâm                | Hoạt động dự kiến                                                                                                                                                                         |
| ------ | ------------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tuần 1 | Lập kế hoạch & thiết lập | Chốt chi tiết phạm vi, xác nhận môi trường theo tài liệu, xác định đối tượng kiểm thử (Auth, Puzzle API, thực thể/endpoint CRUD Admin), chuẩn bị nháp test case                           |
| Tuần 2 | Thiết kế & thực thi sớm  | Hoàn thiện/chỉnh sửa test case, thực thi smoke/ưu tiên cho Auth và Puzzle API, ghi nhận lỗi và hạn chế môi trường                                                                         |
| Tuần 3 | Thực thi trọng tâm       | Thực thi test case CRUD Admin trên UI và API, kiểm thử lại sau sửa lỗi/phương án xử lý, mở rộng kiểm thử tiêu cực/biên trong phạm vi ưu tiên                                              |
| Tuần 4 | Ổn định & kết thúc       | Hoàn tất thực thi in-scope còn lại, chạy kiểm tra smoke/regression chọn lọc, tổng hợp kết quả, xác nhận tiêu chí kết thúc (>= 95% pass, không còn lỗi nghiêm trọng) và ghi nhận phát hiện |

## 13. Vai trò và trách nhiệm

- **Người kiểm thử/Chủ sở hữu/Sinh viên:** Chuẩn bị và cập nhật tài liệu kiểm thử, thực thi kiểm thử, ghi nhận kết quả, báo cáo lỗi/vấn đề và theo dõi trạng thái xử lý. Sửa lỗi, làm rõ hành vi mong đợi, hỗ trợ sẵn sàng môi trường/dữ liệu
- **Người đánh giá/Giảng viên:** Đánh giá các sản phẩm kiểm thử và kết quả theo yêu cầu môn học.

## 14. Giả định và phụ thuộc

- Việc kiểm thử tuân theo quy trình thiết lập/chạy môi trường local được mô tả trong tài liệu repository.
- Các dịch vụ, cấu hình/bí mật cần thiết sẵn sàng cho các chức năng trong phạm vi.
- Phụ thuộc bên ngoài là rủi ro đã biết; sự không ổn định của chúng có thể ảnh hưởng việc thực thi và sẽ được ghi nhận khi phát sinh.
- Phạm vi kiểm thử giới hạn ở các khu vực ưu tiên (Auth, Puzzle API, CRUD Admin), trừ khi có mở rộng chính thức.
