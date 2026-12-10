package com.poly.sof309.ui.utils;

import java.time.Duration;

/**
 * Cấu hình chung cho test giao diện (Selenium).
 * Mỗi giá trị đọc theo thứ tự: -Dkey=... (JVM) → biến môi trường → giá trị mặc định.
 *
 * Ví dụ đổi địa chỉ web:  mvn test -Dui.tests.exclude=none -Dbase.url=http://localhost:8081/chungcu
 */
public final class TestConfig {

    private TestConfig() {
    }

    /** Địa chỉ gốc của web (có context path /chungcu theo SPECIFICATIONS.md mục 7). */
    public static final String BASE_URL = read("base.url", "BASE_URL", "http://localhost:8080/chungcu");

    /** Thời gian chờ tối đa cho WebDriverWait (giây). */
    public static final Duration TIMEOUT = Duration.ofSeconds(
            Long.parseLong(read("ui.timeout", "UI_TIMEOUT", "10")));

    // ---- Tài khoản demo (SPECIFICATIONS.md mục 2, mật khẩu chung 123456) ----
    public static final String DEMO_PASSWORD = read("demo.password", "DEMO_PASSWORD", "123456");
    public static final String USER_CUDAN = "cudan.p101";
    public static final String USER_KETOAN = read("user.ketoan", "USER_KETOAN", "ketoan.lan");

    private static String read(String property, String env, String defaultValue) {
        String value = System.getProperty(property);
        if (value == null || value.isBlank()) {
            value = System.getenv(env);
        }
        return (value == null || value.isBlank()) ? defaultValue : value.trim();
    }
}
