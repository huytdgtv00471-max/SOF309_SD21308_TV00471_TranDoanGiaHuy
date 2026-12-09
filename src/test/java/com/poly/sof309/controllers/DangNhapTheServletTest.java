package com.poly.sof309.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import servlet.DangNhapTheServlet;
import util.NFCTheUtil;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit test cho DangNhapTheServlet (đăng nhập bằng thẻ NFC).
 * Chỉ kiểm thử các nhánh bị từ chối trước khi truy vấn CSDL.
 */
class DangNhapTheServletTest {

    private static final String CTX = "/chungcu";

    private DangNhapTheServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        servlet = new DangNhapTheServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);

        when(request.getMethod()).thenReturn("GET");
        when(request.getContextPath()).thenReturn(CTX);
    }

    private static String loiUrl(String message) {
        return CTX + "/dang-nhap?error=" + URLEncoder.encode(message, StandardCharsets.UTF_8);
    }

    @ParameterizedTest(name = "[{index}] soThe={0} | token={1}")
    @CsvSource(nullValues = "NULL", value = {
            "NULL, NULL",
            "NULL, abcd1234",
            "THE001, NULL",
            "'', abcd1234",
            "THE001, ''",
            "'   ', abcd1234",
            "THE001, '   '"
    })
    @DisplayName("Thiếu số thẻ hoặc token -> báo thiếu thông tin thẻ NFC")
    void thieuThongTinThe(String soThe, String token) throws Exception {
        when(request.getParameter("soThe")).thenReturn(soThe);
        when(request.getParameter("token")).thenReturn(token);

        servlet.service(request, response);

        verify(response).sendRedirect(loiUrl("Thiếu thông tin thẻ NFC."));
        verifyNoMoreInteractions(response);
    }

    @ParameterizedTest(name = "[{index}] soThe={0}")
    @CsvSource({
            "THE001",
            "TH-0002",
            "'  THE003  '",
            "ABCDEFGH123456"
    })
    @DisplayName("Token không khớp số thẻ -> báo thẻ không hợp lệ hoặc bị giả mạo")
    void tokenSaiThiTuChoi(String soThe) throws Exception {
        String tokenDung = NFCTheUtil.sinhToken(soThe);
        String tokenSai = "00000000".equals(tokenDung) ? "ffffffff" : "00000000";

        when(request.getParameter("soThe")).thenReturn(soThe);
        when(request.getParameter("token")).thenReturn(tokenSai);

        servlet.service(request, response);

        verify(response).sendRedirect(loiUrl("Thẻ không hợp lệ hoặc đã bị giả mạo."));
        verifyNoMoreInteractions(response);
    }

    @Test
    @DisplayName("Bị từ chối khi đang có session -> session cũ bị hủy")
    void tuChoiThiHuySessionCu() throws Exception {
        HttpSession session = mock(HttpSession.class);
        when(request.getSession(false)).thenReturn(session);
        when(request.getParameter("soThe")).thenReturn(null);
        when(request.getParameter("token")).thenReturn(null);

        servlet.service(request, response);

        verify(session).invalidate();
        verify(response).sendRedirect(loiUrl("Thiếu thông tin thẻ NFC."));
    }
}
