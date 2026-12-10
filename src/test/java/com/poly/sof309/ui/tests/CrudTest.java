package com.poly.sof309.ui.tests;

import com.poly.sof309.ui.pages.BieuGiaPage;
import com.poly.sof309.ui.pages.LoginPage;
import com.poly.sof309.ui.pages.LoginPage.Role;
import com.poly.sof309.ui.utils.DriverFactory;
import com.poly.sof309.ui.utils.TestConfig;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestMethodOrder;
import org.openqa.selenium.WebDriver;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * [Y4 - Tuần 3] Kịch bản CRUD trên màn hình "Quản lý biểu giá dịch vụ" của Kế toán
 * (TC-KT-16 thêm biểu giá, TC-KT-17 sửa và xóa biểu giá).
 *
 * Thiết kế dữ liệu để chạy lại nhiều lần không làm bẩn database:
 *  - Dịch vụ "Gửi xe máy" (đồng giá, không chia bậc).
 *  - Ngày hiệu lực ở TƯƠNG LAI → biểu giá chỉ ở trạng thái "Sẽ áp dụng", không đụng bộ giá đang áp dụng,
 *    và hệ thống cho phép xóa (không xóa được bộ giá đang áp dụng).
 *  - Ghi chú duy nhất theo thời gian (SELENIUM-...) để tìm đúng dòng vừa tạo.
 *
 * Các test chạy theo thứ tự Thêm → Sửa → Xóa và dùng chung một phiên đăng nhập
 * (vòng đời PER_CLASS) nên chỉ đăng nhập một lần.
 *
 * Chạy: mvn test -Dui.tests.exclude=none -Dtest=CrudTest
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("UI - CRUD Biểu giá dịch vụ (Selenium POM)")
public class CrudTest {

    private static final String LOAI_DICH_VU = "GuiXeMay";
    private static final String DON_GIA_BAN_DAU = "150000";
    private static final String DON_GIA_SAU_KHI_SUA = "175000";

    private WebDriver driver;
    private BieuGiaPage bieuGiaPage;

    private final String ghiChu = "SELENIUM-" + System.currentTimeMillis();
    private final String ngayHieuLuc = LocalDate.now().plusYears(2)
            .plusDays(System.currentTimeMillis() % 2000).toString(); // yyyy-MM-dd
    private boolean daThemThanhCong = false;

    @BeforeAll
    void setUp() {
        driver = DriverFactory.createChrome();
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.login(Role.KETOAN, TestConfig.USER_KETOAN, TestConfig.DEMO_PASSWORD);
        assertTrue(loginPage.waitForUrlContains("/ketoan/"), "Phải đăng nhập Kế toán thành công trước khi test CRUD");
        bieuGiaPage = new BieuGiaPage(driver);
    }

    @AfterAll
    void tearDown() {
        try {
            // Dọn dữ liệu nếu một test ở giữa thất bại, để lần chạy sau không bị rác.
            bieuGiaPage.open();
            if (bieuGiaPage.isRowDisplayed(ghiChu)) {
                bieuGiaPage.xoaBieuGia(ghiChu);
            }
        } catch (RuntimeException ignored) {
            // Dọn dẹp là nỗ lực tốt nhất, không làm hỏng kết quả test.
        } finally {
            if (driver != null) {
                driver.quit();
            }
        }
    }

    @Test
    @Order(1)
    @DisplayName("TC-KT-16: Thêm biểu giá hợp lệ → báo thành công và dòng mới xuất hiện trong bảng")
    void testThemBieuGiaThanhCong() {
        bieuGiaPage.open()
                .themBieuGia(LOAI_DICH_VU, null, null, DON_GIA_BAN_DAU, ngayHieuLuc, ghiChu);

        assertTrue(bieuGiaPage.getSuccessMessage().contains("Đã lưu biểu giá dịch vụ thành công"),
                "Phải hiện thông báo lưu thành công");
        String rowText = bieuGiaPage.getRowText(ghiChu);
        assertTrue(rowText.contains("Gửi xe máy"), "Dòng mới phải thuộc dịch vụ Gửi xe máy: " + rowText);
        assertTrue(rowText.contains("150.000đ"), "Dòng mới phải có đơn giá 150.000đ: " + rowText);
        assertTrue(rowText.contains(ngayHieuLuc), "Dòng mới phải có ngày hiệu lực " + ngayHieuLuc);
        daThemThanhCong = true;
    }

    @Test
    @Order(2)
    @DisplayName("TC-KT-17a: Sửa đơn giá → báo thành công và bảng hiển thị đơn giá mới")
    void testSuaDonGia() {
        assumeTrue(daThemThanhCong, "Bỏ qua vì bước Thêm chưa thành công");

        bieuGiaPage.open().suaDonGia(ghiChu, DON_GIA_SAU_KHI_SUA);

        assertTrue(bieuGiaPage.getSuccessMessage().contains("Đã lưu biểu giá dịch vụ thành công"));
        String rowText = bieuGiaPage.getRowText(ghiChu);
        assertTrue(rowText.contains("175.000đ"), "Đơn giá phải được cập nhật thành 175.000đ: " + rowText);
        assertFalse(rowText.contains("150.000đ"), "Đơn giá cũ không còn hiển thị: " + rowText);
    }

    @Test
    @Order(3)
    @DisplayName("TC-KT-17b: Xóa biểu giá → báo thành công và dòng biến mất khỏi bảng")
    void testXoaBieuGia() {
        assumeTrue(daThemThanhCong, "Bỏ qua vì bước Thêm chưa thành công");

        bieuGiaPage.open().xoaBieuGia(ghiChu);

        assertTrue(bieuGiaPage.getSuccessMessage().contains("Đã xóa biểu giá thành công"));
        assertTrue(bieuGiaPage.waitRowGone(ghiChu), "Dòng đã xóa không còn trong bảng");
        assertFalse(bieuGiaPage.isRowDisplayed(ghiChu));
    }

    @Test
    @Order(4)
    @DisplayName("Thêm biểu giá Điện có Bậc đến ≤ Bậc từ → hệ thống báo lỗi, không lưu dòng nào")
    void testThemBacDenNhoHonBacTuBaoLoi() {
        String ghiChuLoi = "SELENIUM-LOI-" + System.currentTimeMillis();

        bieuGiaPage.open()
                .themBieuGia("Dien", "10", "5", "2000", ngayHieuLuc, ghiChuLoi);

        assertTrue(bieuGiaPage.getErrorMessage().contains("phải lớn hơn Bậc từ"),
                "Phải báo lỗi Bậc đến phải lớn hơn Bậc từ");
        assertFalse(bieuGiaPage.isRowDisplayed(ghiChuLoi), "Dữ liệu sai không được lưu vào bảng");
    }
}
