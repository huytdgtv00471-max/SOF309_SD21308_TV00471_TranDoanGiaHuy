package dao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Unit test cho phần kiểm tra đầu vào của HoaDonDAO.xuatHoaDonHangLoat.
 * Các giá trị biên không hợp lệ bị chặn trước khi mở kết nối CSDL.
 * (Các giá trị hợp lệ như 1/2000 hay 12/2026 sẽ gọi stored procedure nên cần
 * kiểm thử tích hợp với SQL Server, không nằm trong unit test này.)
 */
class HoaDonDAOTest {

    private final HoaDonDAO dao = new HoaDonDAO();

    @ParameterizedTest(name = "[{index}] thang={0}, nam={1}")
    @CsvSource({
            "0, 2026",
            "13, 2026",
            "-1, 2026",
            "100, 2026",
            "0, 1999",
            "13, 0"
    })
    @DisplayName("Tháng ngoài 1-12 -> báo lỗi tháng (kiểm tra tháng trước năm)")
    void thangNgoaiKhoang(int thang, int nam) {
        assertEquals("Tháng phải nằm trong khoảng từ 1 đến 12.", dao.xuatHoaDonHangLoat(thang, nam));
    }

    @ParameterizedTest(name = "[{index}] thang={0}, nam={1}")
    @CsvSource({
            "1, 1999",
            "6, 1999",
            "12, 1999",
            "6, 0",
            "6, -2026"
    })
    @DisplayName("Năm nhỏ hơn 2000 -> báo năm không hợp lệ")
    void namNhoHon2000(int thang, int nam) {
        assertEquals("Năm không hợp lệ.", dao.xuatHoaDonHangLoat(thang, nam));
    }
}
