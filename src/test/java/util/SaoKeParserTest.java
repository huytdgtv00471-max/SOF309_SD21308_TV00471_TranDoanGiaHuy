package util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Unit test cho SaoKeParser (đọc file sao kê khi Kế toán đối soát thanh toán).
 * assertThrows kiểm tra các ngoại lệ nghiệp vụ khi file sao kê sai cấu trúc.
 */
class SaoKeParserTest {

    private static InputStream csv(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }

    // ---------------------- assertThrows: lỗi nghiệp vụ ----------------------

    @Test
    @DisplayName("File rỗng -> ném Exception 'File sao kê rỗng'")
    void fileRongThiNemNgoaiLe() {
        Exception ex = assertThrows(Exception.class, () -> SaoKeParser.parse(csv("")));

        assertEquals("File sao kê rỗng, không có dữ liệu!", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] tiêu đề: {0}")
    @CsvSource({
            "'So tien,Noi dung',   'Không tìm thấy cột Ngày giao dịch trong file sao kê!'",
            "'Ten,Gia tri',        'Không tìm thấy cột Ngày giao dịch trong file sao kê!'",
            "'Ngay,Noi dung',      'Không tìm thấy cột Số tiền / Ghi có trong file sao kê!'",
            "'Ngay,So tien',       'Không tìm thấy cột Nội dung chuyển khoản trong file sao kê!'"
    })
    @DisplayName("Thiếu cột bắt buộc -> ném Exception đúng thông báo")
    void thieuCotBatBuocThiNemNgoaiLe(String tieuDe, String thongBaoMongDoi) {
        Exception ex = assertThrows(Exception.class, () -> SaoKeParser.parse(csv(tieuDe + "\n")));

        assertEquals(thongBaoMongDoi, ex.getMessage());
    }

    // ---------------------- luồng đọc đúng ----------------------

    @Test
    @DisplayName("Phân loại dòng hợp lệ / sai ngày / số tiền 0 / thiếu số tiền")
    void phanLoaiCacDong() throws Exception {
        String noiDung = String.join("\n",
                "Ngay giao dich,So tien,Noi dung,Ma GD",
                "01/12/2026,1.500.000,PHONG P101 THANG 12,GD001",
                "01/12/2026,0,Khong co tien,GD002",
                "32/12/2026,100000,Ngay khong ton tai,GD003",
                "01/12/2026,,Thieu so tien,GD004",
                "",
                "");

        SaoKeParser.ParseResult result = SaoKeParser.parse(csv(noiDung));

        assertEquals(4, result.getTongSoDong());
        assertEquals(1, result.getDanhSach().size());
        assertEquals(2, result.getSoDongLoi());
        assertEquals(1, result.getSoDongBoQua());

        SaoKeParser.DongSaoKe dong = result.getDanhSach().get(0);
        assertEquals(LocalDate.of(2026, 12, 1), dong.getNgayGiaoDich());
        assertEquals(new BigDecimal("1500000"), dong.getSoTien());
        assertEquals("PHONG P101 THANG 12", dong.getNoiDung());
        assertEquals("GD001", dong.getSoThamChieu());
        assertEquals(2, dong.getLineNum());
    }

    @Test
    @DisplayName("Tự nhận diện dấu phân cách ';'")
    void nhanDienDauChamPhay() throws Exception {
        String noiDung = "Ngay;So tien;Noi dung\n01/12/2026;250000;P102 THANG 12\n";

        SaoKeParser.ParseResult result = SaoKeParser.parse(csv(noiDung));

        assertEquals(1, result.getDanhSach().size());
        assertEquals(new BigDecimal("250000"), result.getDanhSach().get(0).getSoTien());
    }

    @Test
    @DisplayName("Bỏ ký tự BOM ở đầu file")
    void boQuaBom() throws Exception {
        String noiDung = "\uFEFFNgay,So tien,Noi dung\n2026-12-03,300000,P103\n";

        SaoKeParser.ParseResult result = SaoKeParser.parse(csv(noiDung));

        assertEquals(1, result.getDanhSach().size());
        assertEquals(LocalDate.of(2026, 12, 3), result.getDanhSach().get(0).getNgayGiaoDich());
    }
}
