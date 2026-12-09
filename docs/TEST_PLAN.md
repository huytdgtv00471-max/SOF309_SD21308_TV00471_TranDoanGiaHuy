# TEST PLAN – Hệ thống Quản lý Chung cư (POLYBUILDING)

| Thông tin | Nội dung |
|---|---|
| Môn học / Lớp | SOF309 / SD21308 |
| Người thực hiện | Trần Đoàn Gia Huy – TV00471 |
| Tài liệu tham chiếu | `SPECIFICATIONS.md`, `TEST_CASES.md` |
| Phiên bản | 1.0 |

---

## 1. Mục tiêu kiểm thử
- Xác minh hệ thống đáp ứng các yêu cầu trong `SPECIFICATIONS.md`.
- Phát hiện sớm lỗi ở các luồng quan trọng: **đăng nhập, phân quyền, hóa đơn – thanh toán, phản ánh sự cố**.
- Đảm bảo mỗi vai trò chỉ truy cập đúng chức năng của mình.

## 2. Phạm vi

### 2.1 Trong phạm vi
| Nhóm | Nội dung kiểm thử |
|---|---|
| Xác thực | Đăng nhập mật khẩu, đăng nhập thẻ NFC, đăng xuất, khóa tài khoản |
| Phân quyền | Chặn truy cập chưa đăng nhập, 403 khi sai vai trò, cô lập dữ liệu giữa các căn hộ |
| Cư dân | Hóa đơn, thanh toán QR, phản ánh, tiện ích, thông báo, bình chọn |
| Lễ tân | Cư dân, thẻ từ, NFC, xe, sự cố, duyệt tiện ích |
| Kế toán | Biểu giá, chỉ số, xuất hóa đơn, nhắc phí, thanh toán, đối soát |
| Bảo vệ | Ca trực, tuần tra, tra cứu |
| Ban quản lý | Tài khoản, nhân sự, thông báo, bình chọn, sơ đồ căn hộ |
| Dữ liệu | Stored procedure xuất hóa đơn, tính số nợ |

### 2.2 Ngoài phạm vi
- Kiểm thử tải/chịu tải quy mô lớn.
- Cổng thanh toán ngân hàng thật.
- Ứng dụng di động và các trang "đang phát triển".

## 3. Chiến lược kiểm thử

| Loại | Cách thực hiện | Công cụ |
|---|---|---|
| Kiểm thử chức năng (black-box) | Chạy từng test case trong `TEST_CASES.md` | Trình duyệt Chrome |
| Kiểm thử phân quyền | Thử truy cập URL của vai trò khác khi đã đăng nhập | Chrome, thanh địa chỉ |
| Kiểm thử giá trị biên và dữ liệu không hợp lệ | Tháng 0/13, năm < 2000, tệp sai định dạng, ô trống | Chrome |
| Kiểm thử tích hợp CSDL | Đối chiếu kết quả trên web với dữ liệu trong SQL Server | SSMS / Azure Data Studio |
| Kiểm thử hồi quy | Chạy lại nhóm test mức ưu tiên Cao sau mỗi lần sửa lỗi | Chrome |
| Kiểm thử đơn vị (tùy chọn) | JUnit 4.13.2 cho `PasswordUtil`, `DisplayUtil`, `HoaDonDAO` | Maven Surefire |

## 4. Môi trường kiểm thử

| Thành phần | Cấu hình |
|---|---|
| Hệ điều hành | Windows 11 |
| JDK | OpenJDK 17.0.2 |
| Application server | Apache Tomcat 10.1 trở lên (Jakarta EE) |
| CSDL | SQL Server, database `QLCCNew2`, nạp từ `QLCCNew2.sql` |
| Trình duyệt | Chrome bản mới nhất, Edge bản mới nhất |
| URL | `http://localhost:8080/chungcu/` |

### Dữ liệu kiểm thử
| Vai trò | Tài khoản | Mật khẩu |
|---|---|---|
| Cư dân | `cudan.p101`, `cudan.p102` | `123456` |
| Lễ tân | `letan.thi` | `123456` |
| Kế toán | `ketoan.linh` | `123456` |
| Kỹ thuật | `kythuat.nam` | `123456` |
| Bảo vệ | `baove.hung` | `123456` |
| Ban quản lý | `bql.truongban` | `123456` |

Chuẩn bị thêm: một tài khoản đã bị khóa, một thẻ NFC hợp lệ, một thẻ hết hạn, một thẻ tạm khóa, một tệp `.jpg` nhỏ hơn 5 MB và một tệp `.pdf` hoặc `.jpg` lớn hơn 5 MB.

## 5. Tiêu chí bắt đầu và kết thúc

**Điều kiện bắt đầu**
- Web chạy được tại `localhost:8080/chungcu/` và đăng nhập được bằng tài khoản demo.
- CSDL đã nạp dữ liệu mẫu.
- `SPECIFICATIONS.md` và `TEST_CASES.md` đã hoàn thành.

**Điều kiện kết thúc**
- 100% test case mức ưu tiên **Cao** được thực hiện và đạt.
- Từ 90% trở lên tổng số test case được thực hiện.
- Không còn lỗi mức **Nghiêm trọng** hoặc **Cao** chưa xử lý.

## 6. Phân loại lỗi

| Mức độ | Mô tả | Ví dụ |
|---|---|---|
| Nghiêm trọng | Hệ thống không dùng được hoặc lộ dữ liệu | Cư dân xem được hóa đơn căn hộ khác; không đăng nhập được |
| Cao | Chức năng chính sai | Số tiền còn nợ tính sai; xuất hóa đơn lỗi |
| Trung bình | Chức năng phụ sai, có cách khắc phục | Thông báo lỗi sai nội dung |
| Thấp | Giao diện, chính tả | Lệch chữ, typo |

## 7. Rủi ro và biện pháp

| Rủi ro | Ảnh hưởng | Biện pháp |
|---|---|---|
| Thiếu thư viện Maven, Tomcat không nạp được Hibernate | Web báo `No Persistence provider` | Reload Maven, kiểm tra `WEB-INF/lib` trước khi test |
| Dữ liệu mẫu bị thay đổi sau các lần test ghi | Kết quả test sau không lặp lại được | Sao lưu CSDL và nạp lại `QLCCNew2.sql` trước mỗi vòng test |
| Chạy trên Tomcat 9 (không hỗ trợ `jakarta.*`) | Web không khởi động | Dùng Tomcat 10.1 hoặc 11 |
| Mật khẩu CSDL khác máy | Không kết nối được SQL Server | Sửa `persistence.xml` theo máy |

## 8. Lịch thực hiện

| Giai đoạn | Công việc | Thời gian |
|---|---|---|
| 1 | Chuẩn bị môi trường và dữ liệu | 0,5 ngày |
| 2 | Test Xác thực + Phân quyền | 0,5 ngày |
| 3 | Test Cư dân và Kế toán (luồng hóa đơn) | 1 ngày |
| 4 | Test Lễ tân, Kỹ thuật, Bảo vệ, Ban quản lý | 1 ngày |
| 5 | Ghi nhận lỗi, sửa và kiểm thử hồi quy | 1 ngày |
| 6 | Tổng hợp báo cáo | 0,5 ngày |

## 9. Sản phẩm bàn giao
- `SPECIFICATIONS.md` – đặc tả hệ thống.
- `TEST_PLAN.md` – kế hoạch kiểm thử (tài liệu này).
- `TEST_CASES.md` – danh sách test case.
- Báo cáo kết quả kiểm thử và danh sách lỗi (cập nhật cột **Kết quả thực tế** trong `TEST_CASES.md`).

## 10. Vai trò
| Vai trò | Người thực hiện | Trách nhiệm |
|---|---|---|
| Kiểm thử viên | Trần Đoàn Gia Huy | Viết và chạy test case, ghi lỗi |
| Giảng viên | Giảng viên môn SOF309 | Nghiệm thu |

