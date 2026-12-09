# SPECIFICATIONS – Hệ thống Quản lý Chung cư (POLYBUILDING)

| Thông tin | Nội dung |
|---|---|
| Môn học | SOF309 |
| Lớp | SD21308 |
| Sinh viên | Trần Đoàn Gia Huy – TV00471 |
| Tên hệ thống | POLYBUILDING – Quản lý chung cư (QLCC) |
| Phiên bản tài liệu | 1.0 |

---

## 1. Giới thiệu

### 1.1 Mục tiêu
Hệ thống web hỗ trợ Ban quản lý chung cư vận hành toàn bộ nghiệp vụ hằng ngày: quản lý cư dân và căn hộ, thu phí dịch vụ, tiếp nhận phản ánh sự cố, đặt tiện ích, kiểm soát ra vào bằng thẻ từ/NFC, tuần tra bảo vệ và thông báo/bình chọn của tòa nhà.

### 1.2 Phạm vi
- Tòa nhà mẫu: **25 tầng, 200 căn hộ**, **6 vai trò** đăng nhập.
- Ứng dụng web chạy trên Tomcat, truy cập tại `http://localhost:8080/chungcu/`.
- Ngoài phạm vi: ứng dụng di động, cổng thanh toán ngân hàng thật (thanh toán QR được ghi nhận và đối soát thủ công/bằng sao kê).

### 1.3 Công nghệ
| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 17 |
| Giao diện | JSP, JSTL, HTML/CSS/JavaScript |
| Web | Jakarta Servlet 6.0 (Tomcat 10.1+) |
| ORM | JPA (Jakarta Persistence 3.1) + Hibernate 6.4.4 |
| Cơ sở dữ liệu | Microsoft SQL Server (database `QLCCNew2`) |
| Bảo mật mật khẩu | BCrypt (`at.favre.lib:bcrypt`) |
| Build | Maven (đóng gói WAR) |

---

## 2. Vai trò người dùng

| Mã | Vai trò | `vaiTro` / `boPhanCode` | Tiền tố URL | Tài khoản demo |
|---|---|---|---|---|
| R1 | Cư dân | `CD` | `/cudan/` | `cudan.p101`, `cudan.p102` |
| R2 | Lễ tân | `NV` / `LeTan` | `/letan/` | `letan.thi`, `letan.mai` |
| R3 | Kỹ thuật | `NV` / `KyThuat` | `/kythuat/` | `kythuat.nam`, `kythuat.duc`, `kt.nam` |
| R4 | Kế toán | `NV` / `KeToan` | `/ketoan/` | `ketoan.linh`, `ketoan.lan` |
| R5 | Bảo vệ | `NV` / `BaoVe` | `/baove/` | `baove.hung`, `baove.tuan`, `baove.son` |
| R6 | Ban quản lý | `BQL` | `/banquanly/` | `bql.truongban`, `bql.admin` |

> Mật khẩu demo: `123456` (nút **Tự động điền mẫu** trên trang đăng nhập điền sẵn tài khoản).

---

## 3. Yêu cầu chức năng

### 3.1 Xác thực và phân quyền (dùng chung)

| Mã | Yêu cầu |
|---|---|
| FR-AUTH-01 | Đăng nhập bằng tên đăng nhập + mật khẩu tại `/dang-nhap`, chọn đúng tab vai trò. |
| FR-AUTH-02 | Mật khẩu lưu dạng băm BCrypt; so khớp bằng `PasswordUtil.verify`. |
| FR-AUTH-03 | Báo lỗi riêng cho: thiếu thông tin, tài khoản không tồn tại, tài khoản bị khóa, sai mật khẩu, chọn sai vai trò. |
| FR-AUTH-04 | Tài khoản Cư dân phải được gán với một căn hộ; tài khoản Nhân viên phải có hồ sơ nhân viên. |
| FR-AUTH-05 | Sau đăng nhập tạo session (`idTaiKhoan`, `vaiTro`, `boPhanCode`, `maCanHo`/`maNhanVien`...) và chuyển hướng đến trang chủ của vai trò. |
| FR-AUTH-06 | Đăng nhập bằng thẻ cư dân/NFC tại `/dang-nhap-the` (kiểm tra token, trạng thái thẻ, hạn thẻ, thẻ đã gắn cư dân). |
| FR-AUTH-07 | `AuthFilter` chặn truy cập khi chưa đăng nhập (chuyển về `/dang-nhap`) và trả **403** khi sai vai trò/bộ phận. |
| FR-AUTH-08 | Tài khoản bị khóa giữa chừng sẽ bị hủy session ở lần gửi yêu cầu kế tiếp. |
| FR-AUTH-09 | Đăng xuất tại `/logout` hủy session. |

### 3.2 Cư dân (`/cudan/`)

| Mã | Chức năng | URL |
|---|---|---|
| FR-CD-01 | Xem bảng điều khiển cá nhân | `/cudan/dashboard` |
| FR-CD-02 | Xem thông tin căn hộ của mình | `/cudan/can-ho` |
| FR-CD-03 | Xem danh sách hóa đơn theo căn hộ, số đã thu, còn nợ | `/cudan/hoa-don` |
| FR-CD-04 | Xem chi tiết hóa đơn và lịch sử giao dịch; chỉ xem được hóa đơn thuộc căn hộ của mình | `/cudan/hoa-don/chi-tiet` |
| FR-CD-05 | Thanh toán hóa đơn bằng QR (giao dịch ở trạng thái chờ xác nhận) | `/cudan/hoa-don/thanh-toan-qr` |
| FR-CD-06 | Gửi phản ánh sự cố: tiêu đề, mô tả, ảnh đính kèm | `/cudan/phan-anh` |
| FR-CD-07 | Xem chi tiết và hủy phản ánh của mình | `/cudan/phan-anh/detail`, `/cudan/phan-anh/huy` |
| FR-CD-08 | Đặt và hủy lịch tiện ích (ngày + khung giờ) | `/cudan/tien-ich`, `/cudan/tien-ich/dat`, `/cudan/tien-ich/huy` |
| FR-CD-09 | Xem thông báo, đánh dấu đã đọc | `/cudan/thong-bao`, `/cudan/mark-read` |
| FR-CD-10 | Bỏ phiếu bình chọn của tòa nhà | `/cudan/bo-phieu` |

### 3.3 Lễ tân (`/letan/`)

| Mã | Chức năng | URL |
|---|---|---|
| FR-LT-01 | Quản lý cư dân: thêm, sửa, chuyển đi | `/letan/cu-dan`, `/letan/cu-dan/them`, `/sua`, `/chuyen-di` |
| FR-LT-02 | Quản lý thẻ từ: cấp thẻ, sửa, đổi trạng thái, gắn cư dân | `/letan/the-tu`, `/cap`, `/sua`, `/doi-trang-thai`, `/cu-dan` |
| FR-LT-03 | Quản lý thẻ NFC | `/letan/nfc-the` |
| FR-LT-04 | Quản lý xe: thêm, sửa, xóa, gắn thẻ | `/letan/quan-ly-xe` |
| FR-LT-05 | Tiếp nhận, xử lý phản ánh sự cố | `/letan/su-co` |
| FR-LT-06 | Duyệt yêu cầu đặt tiện ích | `/letan/tien-ich` |
| FR-LT-07 | Xem thông báo nội bộ, chấm công | `/letan/thong-bao`, `/letan/cham-cong` |

### 3.4 Kỹ thuật (`/kythuat/`)

| Mã | Chức năng | URL |
|---|---|---|
| FR-KT-01 | Danh sách và chi tiết công việc được giao | `/kythuat/cong-viec` |
| FR-KT-02 | Cập nhật tiến độ xử lý sự cố | `/kythuat/cong-viec` |
| FR-KT-03 | Xem lịch sử xử lý | `/kythuat/lich-su` |
| FR-KT-04 | Xem thông báo, chấm công | `/kythuat/thong-bao`, `/kythuat/cham-cong` |

### 3.5 Kế toán (`/ketoan/`)

| Mã | Chức năng | URL |
|---|---|---|
| FR-KTO-01 | Quản lý biểu giá dịch vụ: thêm, sửa, xóa | `/ketoan/bieu-gia` |
| FR-KTO-02 | Nhập chỉ số tiêu thụ (điện, nước...) theo kỳ | `/ketoan/chi-so` |
| FR-KTO-03 | Xuất hóa đơn hàng loạt theo tháng/năm (gọi stored procedure `sp_XuatHoaDonHangLoat`) | `/ketoan/hoa-don/xuat` |
| FR-KTO-04 | Xem danh sách hóa đơn, lọc theo kỳ và trạng thái, xem thống kê phải thu/đã thu/còn nợ | `/ketoan/hoa-don` |
| FR-KTO-05 | Xem chi tiết hóa đơn | `/ketoan/hoa-don/chi-tiet` |
| FR-KTO-06 | Gửi nhắc phí cho căn hộ còn nợ; không gửi trùng trong 7 ngày | `/ketoan/hoa-don/nhac-phi` |
| FR-KTO-07 | Ghi nhận thanh toán; xác nhận hoặc từ chối giao dịch QR đang chờ | `/ketoan/thanh-toan/...` |
| FR-KTO-08 | Đối soát giao dịch bằng sao kê tải lên | `/ketoan/doi-soat/...` |

### 3.6 Bảo vệ (`/baove/`)

| Mã | Chức năng | URL |
|---|---|---|
| FR-BV-01 | Bảng điều khiển ca trực | `/baove/dashboard` |
| FR-BV-02 | Ghi nhật ký ca trực, bàn giao ca | `/baove/ca-truc`, `/ghi`, `/ban-giao` |
| FR-BV-03 | Tuần tra: ghi nhận và quét mã QR điểm tuần tra | `/baove/tuan-tra`, `/ghi`, `/quet` |
| FR-BV-04 | Tra cứu cư dân, xe, thẻ | `/baove/tra-cuu` |

### 3.7 Ban quản lý (`/banquanly/`)

| Mã | Chức năng | URL |
|---|---|---|
| FR-BQL-01 | Bảng điều khiển và thống kê tổng quan | `/banquanly/dashboard`, `/thong-ke` |
| FR-BQL-02 | Sơ đồ căn hộ; xem và cập nhật thông tin căn hộ | `/banquanly/so-do`, `/can-ho-detail`, `/can-ho/cap-nhat` |
| FR-BQL-03 | Quản lý tài khoản (tạo, khóa/mở khóa) | `/banquanly/tai-khoan` |
| FR-BQL-04 | Quản lý nhân sự | `/banquanly/nhan-su` |
| FR-BQL-05 | Phát hành thông báo cho cư dân/căn hộ/nhân viên | `/banquanly/thong-bao` |
| FR-BQL-06 | Tạo và đóng bình chọn (câu hỏi, hạn chót, tỷ lệ túc số) | `/banquanly/binh-chon`, `/dong-binh-chon` |
| FR-BQL-07 | Quản lý mã QR điểm tuần tra | `/banquanly/qr-tuan-tra` |

> Một số trang của Nhân viên mang nhãn **"đang phát triển"** (`/*/dang-phat-trien`); các trang này chỉ hiển thị thông báo, chưa có nghiệp vụ.

---

## 4. Quy tắc nghiệp vụ

| Mã | Quy tắc |
|---|---|
| BR-01 | Chỉ tài khoản `trangThaiHoatDong = HoatDong` mới được vào hệ thống. |
| BR-02 | Cư dân chỉ xem được hóa đơn, phản ánh của **căn hộ mình**. |
| BR-03 | Xuất hóa đơn: tháng trong khoảng 1–12, năm từ 2000 trở lên. |
| BR-04 | Số tiền còn nợ của hóa đơn = tổng tiền − tổng các giao dịch có trạng thái `ThanhCong`. |
| BR-05 | Căn hộ chỉ bị coi là "còn nợ" khi số nợ lớn hơn 0,01. |
| BR-06 | Nhắc phí: cùng một căn hộ, cùng một kỳ, không gửi lại trong vòng 7 ngày. |
| BR-07 | Ảnh phản ánh chỉ nhận `.jpg`, `.jpeg`, `.png`; tối đa 5 MB mỗi tệp, 10 MB mỗi yêu cầu. |
| BR-08 | Phản ánh bắt buộc có tiêu đề và nội dung mô tả. |
| BR-09 | Thẻ chỉ đăng nhập được khi: token hợp lệ, thẻ tồn tại, trạng thái `DangSuDung`, chưa hết hạn và đã gắn cư dân. |
| BR-10 | Bình chọn ở trạng thái `DaDong` hoặc `KhongDuTucSo` thì không nhận thêm phiếu; phải chọn phương án trước khi bỏ phiếu. |
| BR-11 | Bình chọn mới bắt buộc có câu hỏi, hạn chót bỏ phiếu và tỷ lệ túc số. |

---

## 5. Yêu cầu phi chức năng

| Mã | Nhóm | Yêu cầu |
|---|---|---|
| NFR-01 | Bảo mật | Mật khẩu băm BCrypt; mọi trang (trừ danh sách trắng) yêu cầu session hợp lệ. |
| NFR-02 | Bảo mật | Phân quyền theo URL ở `AuthFilter`; trả 403 khi sai vai trò. |
| NFR-03 | Bảo mật | Tiêu đề `Cache-Control: no-store` để không xem lại trang sau khi đăng xuất bằng nút Back. |
| NFR-04 | Hiệu năng | Các trang danh sách phản hồi dưới 3 giây với dữ liệu mẫu 200 căn hộ. |
| NFR-05 | Tương thích | Chạy trên Chrome/Edge bản mới; giao diện hiển thị tốt ở độ rộng ≥ 1280 px. |
| NFR-06 | Ngôn ngữ | Giao diện tiếng Việt, mã hóa UTF-8 (có `EncodingFilter`). |
| NFR-07 | Toàn vẹn | Thao tác ghi nhiều bước (xuất hóa đơn, gửi nhắc phí) chạy trong transaction và rollback khi lỗi. |

---

## 6. Dữ liệu chính

Cơ sở dữ liệu `QLCCNew2` gồm các nhóm bảng chính:

| Nhóm | Bảng / Entity |
|---|---|
| Tài khoản & nhân sự | `taiKhoan`, `nhanVien`, `danhMucVaiTro`, `danhMucBoPhan`, `chamCong` |
| Cư dân & căn hộ | `canHo`, `cuDan`, `quanLyXe`, `theTu`, `theTuChucNang` |
| Tài chính | `bieuGiaDichVu`, `chiSoTieuThu`, `hoaDon`, `chiTietHoaDon`, `giaoDichThanhToan` |
| Sự cố & tiện ích | `phanAnhSuCo`, `lichSuXuLySuCo`, `danhMucTienIch`, `datLichTienIch` |
| Thông báo & bình chọn | `thongBao`, `thongBaoDaDoc`, `binhChon`, `phuongAnBinhChon`, `phieuBau` |
| An ninh | `nhatKyCaTruc`, `nhatKyTuanTra` |

---

## 7. Hướng dẫn chạy

1. Cài JDK 17, SQL Server, Tomcat 10.1+ và Maven.
2. Chạy `QLCCNew2.sql` để tạo CSDL và dữ liệu mẫu (có thể chạy thêm các patch trong `db/patches/`).
3. Sửa `username/password` SQL Server trong `src/main/resources/META-INF/persistence.xml`.
4. Mở project bằng IntelliJ, nạp Maven, deploy artifact `chungcu:war exploded` lên Tomcat với context `/chungcu`.
5. Mở `http://localhost:8080/chungcu/dang-nhap`.

