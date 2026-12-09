# Nhật ký AI: Sinh Đặc tả, Test Plan & Test Case

## 1. Ngữ cảnh & Mục tiêu
- Tuần 1, môn SOF309: cần có `SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md` cho hệ thống quản lý chung cư POLYBUILDING (Servlet + JPA/Hibernate + SQL Server, 6 vai trò).
- Công cụ AI: **Claude** (Anthropic). Lưu ý: tài liệu được sinh trực tiếp từ mã nguồn project đã đưa cho AI, **không dùng công cụ RAG của lớp**.
- Áp dụng cho các chức năng: đăng nhập (mật khẩu, thẻ NFC), phân quyền, hóa đơn – thanh toán, phản ánh sự cố, tiện ích, bình chọn, quản lý thẻ/xe, tuần tra.

## 2. Câu lệnh đã gửi cho AI (Prompt)
> (Tóm tắt) "Dựa trên code project quản lý chung cư đã upload và yêu cầu Tuần 1 (ảnh đính kèm), viết `SPECIFICATIONS.md`, `TEST_PLAN.md`, `TEST_CASES.md`."

Dữ liệu đưa cho AI: file `1.zip` chứa toàn bộ project (servlet, DAO, entity, JSP, `QLCCNew2.sql`) và ảnh bảng yêu cầu Tuần 1.

AI tự đọc và trích xuất từ code: danh sách URL của servlet, quy tắc phân quyền trong `AuthFilter`, logic đăng nhập trong `LoginServlet` và `DangNhapTheServlet`, các thông báo lỗi nghiệp vụ, tài khoản demo trong file SQL.

## 3. Kết quả do AI sinh ra (Raw Output)
Bản gốc nằm trong repo tại commit `Thêm SPECIFICATIONS, TEST_PLAN, TEST_CASES`:

| File | Nội dung do AI sinh |
|---|---|
| `SPECIFICATIONS.md` | Giới thiệu, công nghệ, 6 vai trò, yêu cầu chức năng theo vai trò (kèm URL), 11 quy tắc nghiệp vụ, yêu cầu phi chức năng, dữ liệu, hướng dẫn chạy |
| `TEST_PLAN.md` | Mục tiêu, phạm vi, chiến lược, môi trường, tiêu chí vào/ra, phân loại lỗi, rủi ro, lịch, sản phẩm bàn giao |
| `TEST_CASES.md` | 99 test case chia 10 nhóm (AUTH, NFC, AUTHZ, hóa đơn, kế toán, phản ánh, lễ tân/kỹ thuật, tiện ích/thông báo/bình chọn, ban quản lý, bảo vệ) |

Ví dụ một test case do AI sinh (giữ nguyên):

| ID | Mô tả | Các bước | Kết quả mong đợi |
|---|---|---|---|
| TC-AUTH-11 | Sai mật khẩu | Nhập `cudan.p101` / `saimatkhau` | Báo "Mật khẩu không chính xác." và không vào hệ thống |

## 4. Chỉnh sửa của Sinh viên & Lý do sửa
**Những điểm AI làm thiếu hoặc chưa chắc chắn (AI tự ghi nhận):**
- Không dùng RAG nên nội dung dựa trên việc AI đọc mã nguồn, chưa đối chiếu với tài liệu yêu cầu gốc của thầy.
- Mật khẩu demo `123456` lấy từ màn hình đăng nhập, chưa kiểm tra với toàn bộ tài khoản.
- Tham số URL trong TC-AUTHZ-09/10 (`maHoaDon`, `id`) và một số kết quả mong đợi (hủy phản ánh, đặt trùng khung giờ) được suy ra từ cấu trúc code, chưa chạy thật.
- Một số trang của nhân viên đang ở trạng thái "đang phát triển", không có test case nghiệp vụ.

**Code / Tài liệu hoàn thiện sau khi bạn sửa:**
- _(Sinh viên điền: đã chạy thử các test case nào, case nào kết quả thực tế khác kỳ vọng và đã sửa như thế nào.)_
