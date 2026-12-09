# TEST CASES – Hệ thống Quản lý Chung cư (POLYBUILDING)

- Sinh viên: Trần Đoàn Gia Huy – TV00471 – Lớp SD21308
- URL gốc: `http://localhost:8080/chungcu`
- Mật khẩu các tài khoản demo: `123456`
- Cột **Kết quả thực tế** và **Trạng thái** để trống, điền khi chạy test (Pass / Fail / Blocked).

**Quy ước ưu tiên:** C = Cao, TB = Trung bình, T = Thấp.

---

## 1. Đăng nhập bằng mật khẩu (AUTH)

| ID | Mô tả | Điều kiện trước | Các bước | Dữ liệu | Kết quả mong đợi | Ưu tiên | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|---|---|
| TC-AUTH-01 | Đăng nhập Cư dân thành công | Tài khoản hoạt động | 1. Mở `/dang-nhap` 2. Chọn tab **Cư dân** 3. Nhập thông tin 4. Bấm **Đăng nhập ngay** | `cudan.p101` / `123456` | Báo "Đăng nhập thành công!", chuyển đến trang chủ Cư dân (`/cudan/...`) | C | | |
| TC-AUTH-02 | Đăng nhập Lễ tân thành công | - | Chọn tab **Lễ tân**, nhập thông tin | `letan.thi` / `123456` | Vào trang chủ Lễ tân (`/letan/...`) | C | | |
| TC-AUTH-03 | Đăng nhập Kế toán thành công | - | Chọn tab **Kế toán** | `ketoan.linh` / `123456` | Vào trang chủ Kế toán (`/ketoan/...`) | C | | |
| TC-AUTH-04 | Đăng nhập Kỹ thuật thành công | - | Chọn tab **Kỹ thuật** | `kythuat.nam` / `123456` | Vào trang chủ Kỹ thuật (`/kythuat/...`) | C | | |
| TC-AUTH-05 | Đăng nhập Bảo vệ thành công | - | Chọn tab **Bảo vệ** | `baove.hung` / `123456` | Vào trang chủ Bảo vệ (`/baove/...`) | C | | |
| TC-AUTH-06 | Đăng nhập Ban quản lý thành công | - | Chọn tab **Ban quản lý** | `bql.truongban` / `123456` | Vào trang chủ Ban quản lý (`/banquanly/...`) | C | | |
| TC-AUTH-07 | Dùng nút **Tự động điền mẫu** | Ở trang đăng nhập | Bấm **Tự động điền mẫu** | - | Ô tên đăng nhập và mật khẩu được điền sẵn tài khoản demo của vai trò đang chọn | T | | |
| TC-AUTH-08 | Để trống cả hai ô | - | Bấm **Đăng nhập ngay** khi chưa nhập gì | Trống | Báo "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu." | C | | |
| TC-AUTH-09 | Để trống mật khẩu | - | Nhập tên đăng nhập, bỏ trống mật khẩu | `cudan.p101` / (trống) | Báo "Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu." | TB | | |
| TC-AUTH-10 | Tên đăng nhập không tồn tại | - | Nhập tài khoản lạ | `khongtontai` / `123456` | Báo "Tên đăng nhập không tồn tại." | C | | |
| TC-AUTH-11 | Sai mật khẩu | - | Nhập đúng tài khoản, sai mật khẩu | `cudan.p101` / `saimatkhau` | Báo "Mật khẩu không chính xác." và không vào hệ thống | C | | |
| TC-AUTH-12 | Tài khoản bị khóa | Có một tài khoản `trangThaiHoatDong = Khoa` | Đăng nhập tài khoản đó | Tài khoản bị khóa | Báo "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ Ban quản lý." | C | | |
| TC-AUTH-13 | Chọn sai tab vai trò | - | Chọn tab **Kế toán**, nhập tài khoản Cư dân | `cudan.p101` / `123456` | Báo "Tên đăng nhập hoặc mật khẩu không đúng!" | C | | |
| TC-AUTH-14 | Cư dân chưa gán căn hộ | Tài khoản `CD` chưa có `maCanHo` | Đăng nhập tài khoản đó | - | Báo "Tài khoản cư dân chưa được gán với căn hộ nào. Vui lòng liên hệ Ban quản lý!" | TB | | |
| TC-AUTH-15 | Hiện/ẩn mật khẩu | - | Bấm biểu tượng con mắt ở ô mật khẩu | - | Mật khẩu chuyển giữa dạng chấm và văn bản | T | | |
| TC-AUTH-16 | Đăng xuất | Đã đăng nhập | Bấm **Đăng xuất** (`/logout`) | - | Hủy session, quay về trang đăng nhập | C | | |
| TC-AUTH-17 | Back sau khi đăng xuất | Vừa đăng xuất | Bấm nút Back của trình duyệt | - | Không xem lại được trang cũ; bị chuyển về `/dang-nhap` | C | | |

## 2. Đăng nhập bằng thẻ NFC (NFC)

| ID | Mô tả | Điều kiện trước | Các bước | Dữ liệu | Kết quả mong đợi | Ưu tiên | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|---|---|
| TC-NFC-01 | Thẻ hợp lệ | Thẻ `DangSuDung`, còn hạn, gắn cư dân | Mở `/dang-nhap-the?soThe=...&token=...` | Thẻ hợp lệ | Đăng nhập thành công và vào trang Cư dân | C | | |
| TC-NFC-02 | Thiếu tham số | - | Mở `/dang-nhap-the` không có `soThe`/`token` | - | Báo "Thiếu thông tin thẻ NFC." | TB | | |
| TC-NFC-03 | Token sai | - | Mở URL với token giả | Token sai | Báo "Thẻ không hợp lệ hoặc đã bị giả mạo." | C | | |
| TC-NFC-04 | Thẻ chưa đăng ký | Token khớp số thẻ nhưng thẻ không có trong CSDL | Mở URL | Số thẻ lạ | Báo "Thẻ chưa được đăng ký trong hệ thống." | TB | | |
| TC-NFC-05 | Thẻ tạm khóa | Thẻ `TamKhoa` | Mở URL | - | Báo "Thẻ đang bị tạm khóa." | C | | |
| TC-NFC-06 | Thẻ đã thu hồi | Thẻ `DaThuHoi` | Mở URL | - | Báo "Thẻ đã bị thu hồi." | C | | |
| TC-NFC-07 | Thẻ hết hạn | `ngayHetHan` trước hôm nay | Mở URL | - | Báo "Thẻ đã hết hạn ngày dd/MM/yyyy." | C | | |
| TC-NFC-08 | Thẻ chưa gắn cư dân | Thẻ `DangSuDung` nhưng `maCuDan` rỗng | Mở URL | - | Báo "Thẻ chưa gắn với cư dân nào." | TB | | |

## 3. Phân quyền (AUTHZ)

| ID | Mô tả | Điều kiện trước | Các bước | Dữ liệu | Kết quả mong đợi | Ưu tiên | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|---|---|
| TC-AUTHZ-01 | Truy cập khi chưa đăng nhập | Chưa đăng nhập | Mở trực tiếp `/cudan/hoa-don` | - | Chuyển hướng về `/dang-nhap` | C | | |
| TC-AUTHZ-02 | Cư dân vào trang Ban quản lý | Đăng nhập `cudan.p101` | Mở `/banquanly/dashboard` | - | Trả **403** và hiện trang 403 | C | | |
| TC-AUTHZ-03 | Cư dân vào trang Kế toán | Đăng nhập `cudan.p101` | Mở `/ketoan/hoa-don` | - | Trả 403 | C | | |
| TC-AUTHZ-04 | Kế toán vào trang Lễ tân | Đăng nhập `ketoan.linh` | Mở `/letan/cu-dan` | - | Trả 403 | C | | |
| TC-AUTHZ-05 | Lễ tân vào trang Bảo vệ | Đăng nhập `letan.thi` | Mở `/baove/dashboard` | - | Trả 403 | C | | |
| TC-AUTHZ-06 | Nhân viên vào trang Cư dân | Đăng nhập `baove.hung` | Mở `/cudan/dashboard` | - | Trả 403 | C | | |
| TC-AUTHZ-07 | Ban quản lý vào trang Cư dân | Đăng nhập `bql.truongban` | Mở `/cudan/hoa-don` | - | Trả 403 | TB | | |
| TC-AUTHZ-08 | Tài khoản bị khóa khi đang dùng | Đang đăng nhập; BQL khóa tài khoản đó | Bấm sang một trang khác | - | Session bị hủy, chuyển về `/dang-nhap` | C | | |
| TC-AUTHZ-09 | Cư dân xem hóa đơn căn hộ khác | Đăng nhập `cudan.p101` | Mở `/cudan/hoa-don/chi-tiet?maHoaDon=<id hóa đơn của p102>` (xem tham số trên URL thực tế) | Id hóa đơn khác căn hộ | Không hiển thị dữ liệu hóa đơn của căn hộ khác (thông báo lỗi hoặc không có quyền) | C | | |
| TC-AUTHZ-10 | Cư dân xem phản ánh của người khác | Đăng nhập `cudan.p101` | Mở `/cudan/phan-anh/detail?id=<id phản ánh của p102>` | Id phản ánh khác | Báo phản ánh không tồn tại hoặc không có quyền xem | C | | |

## 4. Cư dân – Hóa đơn và thanh toán (CD-HD)

| ID | Mô tả | Điều kiện trước | Các bước | Dữ liệu | Kết quả mong đợi | Ưu tiên | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|---|---|
| TC-HD-01 | Xem danh sách hóa đơn | Đăng nhập `cudan.p101` | Vào `/cudan/hoa-don` | - | Hiển thị hóa đơn của căn hộ, mới nhất trước; có tổng tiền, đã thu, còn nợ | C | | |
| TC-HD-02 | Xem chi tiết hóa đơn | Có hóa đơn | Bấm vào một hóa đơn | - | Hiển thị các khoản phí, tổng tiền, lịch sử giao dịch | C | | |
| TC-HD-03 | Số còn nợ đúng | Hóa đơn có giao dịch `ThanhCong` | Đối chiếu số trên web với CSDL | - | Còn nợ = tổng tiền − tổng giao dịch `ThanhCong` | C | | |
| TC-HD-04 | Thanh toán QR | Hóa đơn còn nợ | Bấm thanh toán QR | - | Tạo giao dịch trạng thái **Chờ xác nhận**, hiện mã tham chiếu và số tiền | C | | |
| TC-HD-05 | Hóa đơn đã thanh toán đủ | Hóa đơn còn nợ = 0 | Mở chi tiết hóa đơn | - | Không cho tạo thêm thanh toán, hiển thị trạng thái đã thanh toán | TB | | |

## 5. Kế toán – Hóa đơn, nhắc phí, thanh toán (KT)

| ID | Mô tả | Điều kiện trước | Các bước | Dữ liệu | Kết quả mong đợi | Ưu tiên | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|---|---|
| TC-KT-01 | Xem danh sách hóa đơn theo kỳ | Đăng nhập `ketoan.linh` | Vào `/ketoan/hoa-don`, chọn tháng/năm | Tháng/năm có dữ liệu | Hiển thị đúng hóa đơn của kỳ; có thống kê phải thu, đã thu, còn nợ | C | | |
| TC-KT-02 | Lọc theo trạng thái thanh toán | Có hóa đơn nhiều trạng thái | Chọn lần lượt từng trạng thái, rồi **Tất cả** | - | Danh sách lọc đúng; **Tất cả** hiển thị toàn bộ | TB | | |
| TC-KT-03 | Xuất hóa đơn hàng loạt hợp lệ | Đã có chỉ số tiêu thụ kỳ | Chọn kỳ chưa xuất, bấm **Xuất hóa đơn** | Tháng/năm hợp lệ | Sinh hóa đơn cho các căn hộ; không báo lỗi | C | | |
| TC-KT-04 | Xuất hóa đơn khi không chọn kỳ | - | Bấm xuất khi chưa chọn tháng/năm | Trống | Báo "Vui lòng chọn Tháng và Năm hợp lệ để xuất hóa đơn." | C | | |
| TC-KT-05 | Tháng ngoài 1–12 | - | Gửi yêu cầu xuất với tháng 0 hoặc 13 | Tháng = 0, 13 | Báo "Tháng phải nằm trong khoảng từ 1 đến 12." | C | | |
| TC-KT-06 | Năm nhỏ hơn 2000 | - | Gửi yêu cầu xuất với năm 1999 | Năm = 1999 | Báo "Năm không hợp lệ." | TB | | |
| TC-KT-07 | Gửi nhắc phí kỳ có nợ | Kỳ có căn hộ còn nợ | Bấm **Gửi nhắc phí** | Kỳ có nợ | Báo số thông báo đã gửi; mỗi căn còn nợ nhận một thông báo | C | | |
| TC-KT-08 | Gửi nhắc phí không trùng trong 7 ngày | Vừa gửi nhắc phí kỳ đó | Bấm **Gửi nhắc phí** lần 2 cùng kỳ | Cùng kỳ | Báo bỏ qua các căn hộ đã được nhắc trong 7 ngày | C | | |
| TC-KT-09 | Gửi nhắc phí kỳ không còn nợ | Kỳ tất cả đã thanh toán | Bấm **Gửi nhắc phí** | - | Báo "Không có căn hộ nào còn nợ phí trong kỳ T.../...". | TB | | |
| TC-KT-10 | Gửi nhắc phí không chọn kỳ | - | Bấm gửi khi chưa chọn tháng/năm | Trống | Báo "Vui lòng chọn Tháng và Năm hợp lệ để gửi nhắc phí." | TB | | |
| TC-KT-11 | Nội dung thông báo nhắc phí | Sau TC-KT-07 | Đăng nhập cư dân của căn hộ nợ, mở thông báo | - | Thông báo "Nhắc phí tháng M/YYYY" hiển thị tổng tiền, đã thanh toán, còn nợ đúng | TB | | |
| TC-KT-12 | Xác nhận giao dịch QR | Có giao dịch QR chờ xác nhận | Vào `/ketoan/thanh-toan`, bấm **Xác nhận** | - | Giao dịch chuyển `ThanhCong`; số còn nợ giảm tương ứng | C | | |
| TC-KT-13 | Từ chối giao dịch QR | Có giao dịch QR chờ xác nhận | Bấm **Từ chối** | - | Giao dịch không tính vào số đã thu; hóa đơn vẫn còn nợ | C | | |
| TC-KT-14 | Ghi nhận thanh toán thủ công | Hóa đơn còn nợ | Nhập số tiền, phương thức, mã giao dịch, bấm ghi nhận | Số tiền hợp lệ | Ghi nhận thành công, số còn nợ cập nhật | C | | |
| TC-KT-15 | Ghi nhận số tiền không hợp lệ | Hóa đơn còn nợ | Nhập số tiền âm hoặc chữ | `-100`, `abc` | Hệ thống báo lỗi, không tạo giao dịch | C | | |
| TC-KT-16 | Thêm biểu giá | - | Vào `/ketoan/bieu-gia`, thêm biểu giá mới | Dữ liệu hợp lệ | Biểu giá xuất hiện trong danh sách | TB | | |
| TC-KT-17 | Sửa và xóa biểu giá | Có biểu giá | Sửa một biểu giá, sau đó xóa một biểu giá | - | Cập nhật đúng; biểu giá bị xóa không còn trong danh sách | TB | | |
| TC-KT-18 | Lưu chỉ số tiêu thụ | - | Vào `/ketoan/chi-so`, nhập chỉ số, bấm lưu | Chỉ số hợp lệ | Lưu thành công, hiển thị lại đúng giá trị | TB | | |

## 6. Cư dân – Phản ánh sự cố (PA)

| ID | Mô tả | Điều kiện trước | Các bước | Dữ liệu | Kết quả mong đợi | Ưu tiên | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|---|---|
| TC-PA-01 | Gửi phản ánh hợp lệ | Đăng nhập `cudan.p101` | Vào `/cudan/phan-anh`, nhập tiêu đề + mô tả, gửi | Tiêu đề, mô tả đầy đủ | Phản ánh được tạo, xuất hiện trong danh sách của căn hộ | C | | |
| TC-PA-02 | Gửi phản ánh kèm ảnh | - | Đính kèm ảnh `.jpg` nhỏ hơn 5 MB rồi gửi | Ảnh `.jpg` hợp lệ | Gửi thành công, ảnh hiển thị ở trang chi tiết | C | | |
| TC-PA-03 | Thiếu tiêu đề | - | Bỏ trống tiêu đề, nhập mô tả | Tiêu đề trống | Báo "Vui lòng nhập đầy đủ tiêu đề và nội dung mô tả sự cố." | C | | |
| TC-PA-04 | Thiếu mô tả | - | Nhập tiêu đề, bỏ trống mô tả | Mô tả trống | Báo "Vui lòng nhập đầy đủ tiêu đề và nội dung mô tả sự cố." | C | | |
| TC-PA-05 | Ảnh sai định dạng | - | Đính kèm tệp `.pdf` hoặc `.gif` | Tệp `.pdf` | Báo "File hình ảnh không hợp lệ! Chỉ chấp nhận định dạng .jpg, .jpeg, .png." | C | | |
| TC-PA-06 | Ảnh vượt 5 MB | - | Đính kèm ảnh lớn hơn 5 MB | Ảnh > 5 MB | Hệ thống từ chối, không tạo phản ánh | TB | | |
| TC-PA-07 | Xem chi tiết phản ánh | Có phản ánh | Bấm vào một phản ánh | - | Hiển thị nội dung, trạng thái và lịch sử xử lý | TB | | |
| TC-PA-08 | Hủy phản ánh | Phản ánh chưa xử lý xong | Bấm **Hủy** | - | Phản ánh chuyển trạng thái hủy | TB | | |

## 7. Lễ tân và Kỹ thuật (LT / KY)

| ID | Mô tả | Điều kiện trước | Các bước | Dữ liệu | Kết quả mong đợi | Ưu tiên | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|---|---|
| TC-LT-01 | Lễ tân xem phản ánh mới | Có phản ánh từ TC-PA-01 | Đăng nhập `letan.thi`, vào `/letan/su-co` | - | Thấy phản ánh vừa gửi | C | | |
| TC-LT-02 | Thêm cư dân | - | Vào `/letan/cu-dan`, thêm cư dân mới | Họ tên, căn hộ hợp lệ | Cư dân xuất hiện trong danh sách | C | | |
| TC-LT-03 | Chuyển cư dân đi | Có cư dân đang ở | Bấm **Chuyển đi** | - | Cư dân chuyển trạng thái không còn ở | TB | | |
| TC-LT-04 | Cấp thẻ từ cho cư dân | Có cư dân | Vào `/letan/the-tu`, cấp thẻ | Số thẻ hợp lệ | Thẻ được tạo, trạng thái `DangSuDung` | C | | |
| TC-LT-05 | Đổi trạng thái thẻ | Có thẻ | Chuyển thẻ sang tạm khóa | - | Trạng thái cập nhật; thẻ này đăng nhập NFC bị chặn (TC-NFC-05) | C | | |
| TC-LT-06 | Thêm xe cho cư dân | Có cư dân | Vào `/letan/quan-ly-xe`, thêm xe | Biển số hợp lệ | Xe xuất hiện trong danh sách | TB | | |
| TC-LT-07 | Duyệt đặt tiện ích | Có yêu cầu đặt tiện ích từ cư dân | Vào `/letan/tien-ich`, duyệt | - | Trạng thái yêu cầu cập nhật; cư dân thấy kết quả | TB | | |
| TC-KY-01 | Kỹ thuật xem công việc | Có phản ánh đã giao | Đăng nhập `kythuat.nam`, vào `/kythuat/cong-viec` | - | Hiển thị các công việc được giao | C | | |
| TC-KY-02 | Cập nhật tiến độ xử lý | Có công việc | Cập nhật trạng thái xử lý | - | Trạng thái đổi và ghi vào lịch sử (`/kythuat/lich-su`) | C | | |

## 8. Cư dân – Tiện ích, thông báo, bình chọn (TI / TB / BC)

| ID | Mô tả | Điều kiện trước | Các bước | Dữ liệu | Kết quả mong đợi | Ưu tiên | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|---|---|
| TC-TI-01 | Đặt lịch tiện ích hợp lệ | Đăng nhập cư dân | Vào `/cudan/tien-ich`, chọn tiện ích, ngày, khung giờ, đặt | Ngày tương lai, khung giờ còn trống | Tạo yêu cầu đặt lịch thành công | C | | |
| TC-TI-02 | Đặt trùng khung giờ | Khung giờ đã có người đặt | Đặt lại cùng tiện ích, ngày, khung giờ | Khung giờ đã đặt | Hệ thống báo lỗi, không tạo trùng | C | | |
| TC-TI-03 | Hủy lịch đã đặt | Có lịch đã đặt | Bấm **Hủy** | - | Lịch chuyển trạng thái hủy | TB | | |
| TC-TB-01 | Xem thông báo | Có thông báo | Vào `/cudan/thong-bao` | - | Hiển thị danh sách thông báo, thông báo chưa đọc được đánh dấu | TB | | |
| TC-TB-02 | Đánh dấu đã đọc | Có thông báo chưa đọc | Mở một thông báo | - | Thông báo chuyển trạng thái đã đọc, số chưa đọc giảm | TB | | |
| TC-BC-01 | Bỏ phiếu bình chọn | Có bình chọn đang mở | Chọn một phương án, bấm **Bỏ phiếu** | Phương án hợp lệ | Phiếu được ghi nhận | C | | |
| TC-BC-02 | Bỏ phiếu khi chưa chọn | Có bình chọn đang mở | Bấm **Bỏ phiếu** không chọn phương án | - | Báo "Vui lòng chọn phương án trước khi bấm Bỏ phiếu." | C | | |
| TC-BC-03 | Bỏ phiếu bình chọn đã đóng | Bình chọn `DaDong` hoặc `KhongDuTucSo` | Thử bỏ phiếu | - | Không cho bỏ phiếu | C | | |

## 9. Ban quản lý (BQL)

| ID | Mô tả | Điều kiện trước | Các bước | Dữ liệu | Kết quả mong đợi | Ưu tiên | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|---|---|
| TC-BQL-01 | Xem bảng điều khiển | Đăng nhập `bql.truongban` | Mở `/banquanly/dashboard` | - | Hiển thị số liệu tổng quan, không lỗi | C | | |
| TC-BQL-02 | Xem sơ đồ căn hộ | - | Mở `/banquanly/so-do` | - | Hiển thị sơ đồ 25 tầng / 200 căn hộ | TB | | |
| TC-BQL-03 | Cập nhật thông tin căn hộ | - | Mở chi tiết căn hộ, sửa thông tin, lưu | Dữ liệu hợp lệ | Thông tin được cập nhật | TB | | |
| TC-BQL-04 | Khóa tài khoản | Có tài khoản hoạt động | Vào `/banquanly/tai-khoan`, khóa tài khoản | `cudan.p102` | Tài khoản chuyển `Khoa`; đăng nhập lại báo bị khóa (TC-AUTH-12) | C | | |
| TC-BQL-05 | Mở khóa tài khoản | Tài khoản đang bị khóa | Mở khóa | - | Đăng nhập lại được | C | | |
| TC-BQL-06 | Phát hành thông báo | - | Vào `/banquanly/thong-bao`, tạo thông báo gửi cư dân | Tiêu đề, nội dung | Cư dân thấy thông báo mới | C | | |
| TC-BQL-07 | Tạo bình chọn hợp lệ | - | Vào `/banquanly/binh-chon`, nhập câu hỏi, hạn chót, tỷ lệ túc số, phương án | Đủ thông tin | Bình chọn mới xuất hiện cho cư dân | C | | |
| TC-BQL-08 | Tạo bình chọn thiếu câu hỏi | - | Bỏ trống câu hỏi | Câu hỏi trống | Báo "Vui lòng nhập câu hỏi bình chọn." | TB | | |
| TC-BQL-09 | Tạo bình chọn thiếu hạn chót | - | Bỏ trống hạn chót | Hạn chót trống | Báo "Vui lòng nhập hạn chót bỏ phiếu." | TB | | |
| TC-BQL-10 | Tạo bình chọn thiếu tỷ lệ túc số | - | Bỏ trống tỷ lệ túc số | Tỷ lệ trống | Báo "Vui lòng nhập tỷ lệ túc số." | TB | | |
| TC-BQL-11 | Đóng bình chọn | Có bình chọn đang mở | Bấm đóng bình chọn | - | Trạng thái chuyển `DaDong` hoặc `KhongDuTucSo` theo túc số | TB | | |

## 10. Bảo vệ (BV)

| ID | Mô tả | Điều kiện trước | Các bước | Dữ liệu | Kết quả mong đợi | Ưu tiên | Kết quả thực tế | Trạng thái |
|---|---|---|---|---|---|---|---|---|
| TC-BV-01 | Xem bảng điều khiển ca trực | Đăng nhập `baove.hung` | Mở `/baove/dashboard` | - | Hiển thị thông tin ca trực | TB | | |
| TC-BV-02 | Ghi nhật ký ca trực | - | Vào `/baove/ca-truc`, ghi nội dung, lưu | Nội dung hợp lệ | Bản ghi xuất hiện trong nhật ký | TB | | |
| TC-BV-03 | Bàn giao ca | Có ca đang trực | Bấm **Bàn giao** | - | Ca được bàn giao, ghi nhận trong nhật ký | TB | | |
| TC-BV-04 | Quét điểm tuần tra | Có mã QR tuần tra | Vào `/baove/tuan-tra`, quét mã | Mã QR hợp lệ | Ghi nhận điểm tuần tra vừa quét | TB | | |
| TC-BV-05 | Tra cứu cư dân/xe | Có dữ liệu | Vào `/baove/tra-cuu`, nhập từ khóa | Từ khóa tồn tại | Hiển thị kết quả khớp; từ khóa không có thì báo không tìm thấy | TB | | |

---

## Tổng hợp

| Nhóm | Số test case |
|---|---|
| Đăng nhập mật khẩu (AUTH) | 17 |
| Đăng nhập thẻ NFC | 8 |
| Phân quyền (AUTHZ) | 10 |
| Cư dân – Hóa đơn | 5 |
| Kế toán | 18 |
| Phản ánh sự cố | 8 |
| Lễ tân và Kỹ thuật | 9 |
| Tiện ích, thông báo, bình chọn | 8 |
| Ban quản lý | 11 |
| Bảo vệ | 5 |
| **Tổng** | **99** |

