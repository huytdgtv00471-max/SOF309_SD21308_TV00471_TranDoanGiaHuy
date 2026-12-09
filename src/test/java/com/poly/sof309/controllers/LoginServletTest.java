package com.poly.sof309.controllers;

import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import servlet.LoginServlet;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit test cho LoginServlet (controller đăng nhập).
 * Chỉ kiểm thử các nhánh chạy TRƯỚC khi truy cập CSDL nên không cần SQL Server.
 */
class LoginServletTest {

    private static final String JSON_THIEU_THONG_TIN =
            "{\"success\":false,\"message\":\"Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.\"}";

    private LoginServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private StringWriter body;

    @BeforeEach
    void setUp() throws IOException {
        servlet = new LoginServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        body = new StringWriter();

        when(request.getMethod()).thenReturn("POST");
        when(response.getWriter()).thenReturn(new PrintWriter(body, true));
    }

    // ---------------------------------------------------------------
    // Kiểm tra biên của form đăng nhập (@ParameterizedTest + @CsvSource)
    // ---------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] tenDangNhap={0} | matKhau={1}")
    @CsvSource(nullValues = "NULL", value = {
            "NULL, NULL",
            "NULL, 123456",
            "cudan.p101, NULL",
            "'', ''",
            "'', 123456",
            "cudan.p101, ''",
            "'   ', 123456",
            "cudan.p101, '   '",
            "'   ', '   '"
    })
    @DisplayName("Thiếu tên đăng nhập hoặc mật khẩu -> báo lỗi, không tạo session")
    void dangNhapThieuThongTin(String tenDangNhap, String matKhau) throws Exception {
        when(request.getParameter("tenDangNhap")).thenReturn(tenDangNhap);
        when(request.getParameter("matKhau")).thenReturn(matKhau);
        when(request.getParameter("vaiTro")).thenReturn("cudan");

        servlet.service(request, response);

        assertEquals(JSON_THIEU_THONG_TIN, body.toString());
        verify(response).setContentType("application/json;charset=UTF-8");
        verify(request, never()).getSession(anyBoolean());
    }

    // ---------------------------------------------------------------
    // Điều hướng theo vai trò / bộ phận (hàm public static)
    // ---------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] {0} | vaiTro={1} | boPhan={2} -> {3}")
    @CsvSource(nullValues = "NULL", value = {
            "/chungcu, CD, NULL, /chungcu/cudan/thong-bao",
            "/chungcu, cd, NULL, /chungcu/cudan/thong-bao",
            "/chungcu, BQL, BanQuanLy, /chungcu/banquanly/binh-chon",
            "/chungcu, NV, LeTan, /chungcu/letan/su-co",
            "/chungcu, NV, LT, /chungcu/letan/su-co",
            "/chungcu, NV, KyThuat, /chungcu/kythuat/cong-viec",
            "/chungcu, NV, NVKT, /chungcu/kythuat/cong-viec",
            "/chungcu, NV, KeToan, /chungcu/ketoan/chi-so",
            "/chungcu, NV, KT, /chungcu/ketoan/chi-so",
            "/chungcu, NV, BaoVe, /chungcu/baove/dashboard",
            "/chungcu, NV, BV, /chungcu/baove/dashboard",
            "/chungcu, NV, BanQuanLy, /chungcu/banquanly/binh-chon",
            "/chungcu, NV, MAIN, /chungcu/banquanly/binh-chon",
            "/chungcu, NV, '  LeTan  ', /chungcu/letan/su-co",
            "/chungcu, NV, letan, /chungcu/dang-nhap",
            "/chungcu, NV, KhongTonTai, /chungcu/dang-nhap",
            "/chungcu, NV, NULL, /chungcu/dang-nhap",
            "/chungcu, NV, '', /chungcu/dang-nhap",
            "/chungcu, KhachLa, NULL, /chungcu/index.jsp",
            "/chungcu, NULL, NULL, /chungcu/index.jsp",
            "'', CD, NULL, /cudan/thong-bao"
    })
    @DisplayName("calculateRedirectUrl trả về đúng trang chủ của từng vai trò")
    void calculateRedirectUrl(String contextPath, String vaiTro, String boPhanCode, String expected) {
        assertEquals(expected, LoginServlet.calculateRedirectUrl(contextPath, vaiTro, boPhanCode));
    }

    // ---------------------------------------------------------------
    // assertThrows: ngoại lệ phải được ném ra ngoài, không bị nuốt mất
    // ---------------------------------------------------------------
    @Test
    @DisplayName("Mất kết nối khi ghi phản hồi -> IOException được ném ra")
    void ghiPhanHoiLoiThiNemIOException() throws IOException {
        doThrow(new IOException("Mất kết nối")).when(response).getWriter();
        when(request.getParameter("tenDangNhap")).thenReturn("cudan.p101");
        when(request.getParameter("matKhau")).thenReturn("123456");

        IOException ex = assertThrows(IOException.class, () -> servlet.service(request, response));

        assertEquals("Mất kết nối", ex.getMessage());
    }

    @Test
    @DisplayName("Yêu cầu không phải HTTP -> ServletException")
    void yeuCauKhongPhaiHttpThiNemServletException() {
        ServletRequest req = mock(ServletRequest.class);
        ServletResponse res = mock(ServletResponse.class);

        assertThrows(ServletException.class, () -> servlet.service(req, res));
    }
}
