package com.poly.sof309.controllers;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import servlet.KeToanHoaDonServlet;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit test cho KeToanHoaDonServlet: kiểm tra biên tham số Tháng/Năm của form
 * "Xuất hóa đơn" và "Gửi nhắc phí". Các giá trị không phải số hợp lệ bị chặn
 * trước khi gọi DAO nên không cần SQL Server.
 */
class KeToanHoaDonServletTest {

    private static final String MSG_XUAT = "Vui lòng chọn Tháng và Năm hợp lệ để xuất hóa đơn.";
    private static final String MSG_NHAC_PHI = "Vui lòng chọn Tháng và Năm hợp lệ để gửi nhắc phí.";

    private KeToanHoaDonServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;

    @BeforeEach
    void setUp() {
        servlet = new KeToanHoaDonServlet();
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);

        when(request.getMethod()).thenReturn("POST");
        when(request.getContextPath()).thenReturn("/chungcu");
    }

    @ParameterizedTest(name = "[{index}] {0} | thang={1} | nam={2}")
    @CsvSource(nullValues = "NULL", value = {
            "/chungcu/ketoan/hoa-don/xuat, NULL, 2026",
            "/chungcu/ketoan/hoa-don/xuat, 6, NULL",
            "/chungcu/ketoan/hoa-don/xuat, NULL, NULL",
            "/chungcu/ketoan/hoa-don/xuat, '', 2026",
            "/chungcu/ketoan/hoa-don/xuat, 6, ''",
            "/chungcu/ketoan/hoa-don/xuat, abc, 2026",
            "/chungcu/ketoan/hoa-don/xuat, 6, xyz",
            "/chungcu/ketoan/hoa-don/xuat, 1.5, 2026",
            "/chungcu/ketoan/hoa-don/xuat, ' 6', 2026",
            "/chungcu/ketoan/hoa-don/xuat, 6, '2026 '",
            "/chungcu/ketoan/hoa-don/xuat, 99999999999, 2026",
            "/chungcu/ketoan/hoa-don/nhac-phi, NULL, 2026",
            "/chungcu/ketoan/hoa-don/nhac-phi, 6, NULL",
            "/chungcu/ketoan/hoa-don/nhac-phi, '', ''",
            "/chungcu/ketoan/hoa-don/nhac-phi, abc, 2026",
            "/chungcu/ketoan/hoa-don/nhac-phi, 6, xyz",
            "/chungcu/ketoan/hoa-don/nhac-phi, 1.5, 2026"
    })
    @DisplayName("Tháng/Năm không phải số nguyên hợp lệ -> chuyển hướng kèm thông báo lỗi")
    void thangNamKhongHopLe(String uri, String thang, String nam) throws Exception {
        when(request.getRequestURI()).thenReturn(uri);
        when(request.getParameter("thang")).thenReturn(thang);
        when(request.getParameter("nam")).thenReturn(nam);

        servlet.service(request, response);

        String message = uri.endsWith("/xuat") ? MSG_XUAT : MSG_NHAC_PHI;
        String expected = "/chungcu/ketoan/hoa-don?error=" + URLEncoder.encode(message, StandardCharsets.UTF_8);
        verify(response).sendRedirect(expected);
        verifyNoMoreInteractions(response);
    }

    @Test
    @DisplayName("POST tới đường dẫn khác -> quay về danh sách hóa đơn")
    void duongDanKhacQuayVeDanhSach() throws Exception {
        when(request.getRequestURI()).thenReturn("/chungcu/ketoan/hoa-don");

        servlet.service(request, response);

        verify(response).sendRedirect("/chungcu/ketoan/hoa-don");
        verifyNoMoreInteractions(response);
    }
}
