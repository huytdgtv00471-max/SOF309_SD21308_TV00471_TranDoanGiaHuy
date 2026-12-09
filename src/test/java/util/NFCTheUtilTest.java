package util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Unit test cho NFCTheUtil: sinh và kiểm tra token đăng nhập bằng thẻ. */
class NFCTheUtilTest {

    @Test
    @DisplayName("sinhToken: 8 ký tự hex, ổn định và bỏ khoảng trắng hai đầu")
    void sinhTokenOnDinh() {
        String token = NFCTheUtil.sinhToken("THE001");

        assertEquals(8, token.length());
        assertTrue(token.matches("[0-9a-f]{8}"));
        assertEquals(token, NFCTheUtil.sinhToken("THE001"));
        assertEquals(token, NFCTheUtil.sinhToken("  THE001  "));
        assertNotEquals(token, NFCTheUtil.sinhToken("THE002"));
    }

    @Test
    @DisplayName("kiemTraToken: token đúng được chấp nhận (không phân biệt hoa thường)")
    void tokenDungDuocChapNhan() {
        String token = NFCTheUtil.sinhToken("THE001");

        assertTrue(NFCTheUtil.kiemTraToken("THE001", token));
        assertTrue(NFCTheUtil.kiemTraToken("THE001", token.toUpperCase()));
        assertTrue(NFCTheUtil.kiemTraToken("  THE001 ", "  " + token + " "));
    }

    @ParameterizedTest(name = "[{index}] soThe={0} | token={1} -> bị từ chối")
    @CsvSource(nullValues = "NULL", value = {
            "NULL, abcd1234",
            "THE001, NULL",
            "THE001, ''",
            "THE001, '   '",
            "THE001, 00000000",
            "THE001, khongphaihex"
    })
    @DisplayName("kiemTraToken: dữ liệu thiếu hoặc sai bị từ chối")
    void tokenSaiBiTuChoi(String soThe, String token) {
        assertFalse(NFCTheUtil.kiemTraToken(soThe, token));
    }

    @Test
    @DisplayName("buildLoginUrl: bỏ dấu '/' cuối, mã hóa số thẻ và gắn token")
    void buildLoginUrlDungDinhDang() {
        String url = NFCTheUtil.buildLoginUrl("http://localhost:8080/chungcu//", "THE 001");

        assertEquals("http://localhost:8080/chungcu/dang-nhap-the?soThe=THE+001&token="
                + NFCTheUtil.sinhToken("THE 001"), url);
    }
}
