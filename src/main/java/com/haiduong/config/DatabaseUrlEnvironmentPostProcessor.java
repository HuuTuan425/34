package com.haiduong.config;

import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cho phép đặt biến môi trường DB_URL bằng đúng dòng "Service URI" mà nhà cung cấp MySQL đưa ra
 * (ví dụ Aiven: {@code mysql://avnadmin:matkhau@mysql-xxx.aivencloud.com:12345/defaultdb?ssl-mode=REQUIRED}).
 * Dòng đó được tự đổi sang dạng JDBC kèm tài khoản / mật khẩu, nên không cần tự ghép HOST:PORT
 * hay đặt riêng DB_USERNAME / DB_PASSWORD.
 * <p>
 * Nếu DB_URL đã ở dạng {@code jdbc:...} thì giữ nguyên (chỉ cắt khoảng trắng thừa).
 */
public class DatabaseUrlEnvironmentPostProcessor implements EnvironmentPostProcessor {

    static final String MYSQL_DIALECT = "org.hibernate.dialect.MySQLDialect";

    static final String JDBC_OPTIONS =
            "useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh";

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        String raw = environment.getProperty("DB_URL");
        if (raw == null || raw.isBlank()) {
            return;
        }
        Map<String, Object> props = new LinkedHashMap<>(toDataSourceProperties(raw));
        // Chỉ định sẵn dialect MySQL: TiDB (tương thích MySQL) thiếu bảng information_schema.KEYWORDS
        // nên Hibernate không tự dò được loại CSDL và báo "Unable to determine Dialect".
        String finalUrl = (String) props.getOrDefault("spring.datasource.url", raw.strip());
        if (finalUrl.startsWith("jdbc:mysql:")) {
            props.putIfAbsent("spring.jpa.database-platform", MYSQL_DIALECT);
        }
        if (!props.isEmpty()) {
            environment.getPropertySources().addFirst(new MapPropertySource("dbUrlFromServiceUri", props));
        }
    }

    /** Đổi DB_URL thành các thuộc tính spring.datasource.*; rỗng nếu không cần đổi. */
    static Map<String, Object> toDataSourceProperties(String raw) {
        String value = raw.strip();
        Map<String, Object> props = new LinkedHashMap<>();
        if (value.startsWith("jdbc:")) {
            if (!value.equals(raw)) {
                props.put("spring.datasource.url", value);
            }
            // Chuỗi JDBC có sẵn user=...&password=... (ví dụ TiDB Cloud) → dùng luôn làm tài khoản
            int q = value.indexOf('?');
            if (q > 0) {
                for (String pair : value.substring(q + 1).split("&")) {
                    int eq = pair.indexOf('=');
                    if (eq > 0) {
                        String key = pair.substring(0, eq);
                        if (key.equals("user")) {
                            props.put("spring.datasource.username", decode(pair.substring(eq + 1)));
                        } else if (key.equals("password")) {
                            props.put("spring.datasource.password", decode(pair.substring(eq + 1)));
                        }
                    }
                }
            }
            return props;
        }
        if (!value.startsWith("mysql://")) {
            return props;
        }

        URI uri = URI.create(value);
        String database = uri.getPath() == null || uri.getPath().length() <= 1
                ? "defaultdb" : uri.getPath().substring(1);
        int port = uri.getPort() > 0 ? uri.getPort() : 3306;

        StringBuilder jdbc = new StringBuilder("jdbc:mysql://")
                .append(uri.getHost()).append(':').append(port).append('/').append(database)
                .append('?').append(JDBC_OPTIONS);
        String sslMode = sslModeFrom(uri.getRawQuery());
        jdbc.append("&sslMode=").append(sslMode != null ? sslMode : "REQUIRED");
        props.put("spring.datasource.url", jdbc.toString());

        String userInfo = uri.getRawUserInfo();
        if (userInfo != null && !userInfo.isEmpty()) {
            int colon = userInfo.indexOf(':');
            String user = colon >= 0 ? userInfo.substring(0, colon) : userInfo;
            props.put("spring.datasource.username", decode(user));
            if (colon >= 0) {
                props.put("spring.datasource.password", decode(userInfo.substring(colon + 1)));
            }
        }
        return props;
    }

    /** Đọc ssl-mode / sslMode trong phần query của URI (ví dụ ssl-mode=REQUIRED). */
    private static String sslModeFrom(String query) {
        if (query == null) {
            return null;
        }
        for (String pair : query.split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                String key = pair.substring(0, eq).replace("-", "").toLowerCase();
                if (key.equals("sslmode")) {
                    return decode(pair.substring(eq + 1)).toUpperCase();
                }
            }
        }
        return null;
    }

    private static String decode(String s) {
        return URLDecoder.decode(s.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
