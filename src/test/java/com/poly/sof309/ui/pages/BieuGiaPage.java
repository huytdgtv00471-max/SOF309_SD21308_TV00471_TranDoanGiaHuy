package com.poly.sof309.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/**
 * Page Object cho màn hình CRUD "Quản lý biểu giá dịch vụ" của Kế toán
 * ({@code /ketoan/bieu-gia}, file ketoan/bieu-gia.jsp).
 *
 * Màn hình gồm: bảng danh sách + modal Bootstrap dùng chung cho Thêm / Sửa,
 * nút Xóa nằm trong từng dòng (có hộp thoại confirm() của trình duyệt).
 * Sau mỗi thao tác lưu/xóa, server redirect về trang này kèm ?msg=... hoặc ?error=...
 *
 * Mỗi dòng dữ liệu được nhận diện bằng cột "Nguồn giá / Ghi chú" (một chuỗi duy nhất do test tự sinh),
 * vì mã id của biểu giá do database cấp nên test không biết trước.
 */
public class BieuGiaPage extends BasePage {

    // ---------- Locator của trang ----------
    private final By btnThemMoi = By.xpath("//button[contains(normalize-space(.),'Thêm Biểu Giá Mới')]");
    private final By alertSuccess = By.cssSelector(".alert-success");
    private final By alertError = By.cssSelector(".alert-danger");

    // ---------- Locator của modal Thêm/Sửa ----------
    private final By modalShown = By.cssSelector("#modalBieuGia.show");
    private final By modalTitle = By.id("modalTitle");
    private final By ddlLoaiDichVu = By.id("bgLoai");
    private final By txtBacTu = By.id("bgBacTu");
    private final By txtBacDen = By.id("bgBacDen");
    private final By txtDonGia = By.id("bgDonGia");
    private final By txtHieuLuc = By.id("bgHieuLuc");
    private final By txtNguonGia = By.id("bgNguonGia");
    private final By btnLuu = By.cssSelector("#formBieuGia button[type='submit']");

    public BieuGiaPage(WebDriver driver) {
        super(driver);
    }

    // ---------- Locator động theo dòng ----------

    /** Dòng của bảng có cột ghi chú chứa chuỗi {@code note}. */
    private By rowOf(String note) {
        return By.xpath("//table//tr[td//small[contains(normalize-space(.), '" + note + "')]]");
    }

    private By editButtonOf(String note) {
        return By.xpath("//table//tr[td//small[contains(normalize-space(.), '" + note + "')]]"
                + "//button[contains(@class,'btn-edit-bieugia')]");
    }

    private By deleteButtonOf(String note) {
        return By.xpath("//table//tr[td//small[contains(normalize-space(.), '" + note + "')]]"
                + "//form[contains(@action,'/bieu-gia/xoa')]//button[@type='submit']");
    }

    // ---------- Mở trang ----------

    public BieuGiaPage open() {
        open("/ketoan/bieu-gia");
        waitVisible(btnThemMoi);
        return this;
    }

    // ---------- Thêm ----------

    /**
     * Mở modal, điền form và bấm Lưu.
     * Tham số {@code bacTu}/{@code bacDen} để {@code null} nếu dịch vụ không dùng bậc
     * (Phí quản lý, Gửi xe ô tô, Gửi xe máy: hai ô này bị khóa chỉ-đọc bởi JavaScript của trang).
     */
    public BieuGiaPage themBieuGia(String loaiDichVu, String bacTu, String bacDen,
                                   String donGia, String hieuLucTu, String nguonGia) {
        click(btnThemMoi);
        waitModalFullyShown();
        fillForm(loaiDichVu, bacTu, bacDen, donGia, hieuLucTu, nguonGia);
        click(btnLuu);
        return this;
    }

    // ---------- Sửa ----------

    /** Bấm "Sửa" ở dòng có ghi chú {@code note}, đổi đơn giá rồi lưu. */
    public BieuGiaPage suaDonGia(String note, String donGiaMoi) {
        click(editButtonOf(note));
        waitModalFullyShown();
        type(txtDonGia, donGiaMoi);
        click(btnLuu);
        return this;
    }

    // ---------- Xóa ----------

    /** Bấm "Xóa" ở dòng có ghi chú {@code note} và đồng ý hộp thoại xác nhận. */
    public BieuGiaPage xoaBieuGia(String note) {
        click(deleteButtonOf(note));
        acceptConfirmDialog();
        return this;
    }

    // ---------- Đọc kết quả ----------

    public String getSuccessMessage() {
        return getText(alertSuccess);
    }

    public String getErrorMessage() {
        return getText(alertError);
    }

    public boolean isRowDisplayed(String note) {
        return isPresent(rowOf(note));
    }

    /** Chờ dòng xuất hiện (sau redirect) rồi trả về toàn bộ chữ trong dòng. */
    public String getRowText(String note) {
        return waitVisible(rowOf(note)).getText();
    }

    public boolean waitRowGone(String note) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(rowOf(note)));
    }

    public String getModalTitle() {
        return getText(modalTitle);
    }

    // ---------- Hàm hỗ trợ nội bộ ----------

    private void fillForm(String loaiDichVu, String bacTu, String bacDen,
                          String donGia, String hieuLucTu, String nguonGia) {
        new Select(waitVisible(ddlLoaiDichVu)).selectByValue(loaiDichVu);
        if (bacTu != null) {
            type(txtBacTu, bacTu);
        }
        if (bacDen != null) {
            type(txtBacDen, bacDen);
        }
        type(txtDonGia, donGia);
        setValueByJs(txtHieuLuc, hieuLucTu); // định dạng yyyy-MM-dd
        type(txtNguonGia, nguonGia);
    }

    /**
     * Modal Bootstrap có hiệu ứng "fade" (trượt xuống ~0,3 giây). Chờ hiệu ứng kết thúc
     * (transform về trạng thái không dịch chuyển) để tránh click trượt/ElementClickInterceptedException.
     */
    private void waitModalFullyShown() {
        waitVisible(modalShown);
        wait.until(d -> {
            Object transform = ((JavascriptExecutor) d).executeScript(
                    "return getComputedStyle(document.querySelector('#modalBieuGia .modal-dialog')).transform;");
            return "none".equals(transform) || "matrix(1, 0, 0, 1, 0, 0)".equals(transform);
        });
    }
}
