package com.haiduong;

import com.haiduong.config.DatabaseUrlEnvironmentPostProcessorAccess;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseUrlTest {

    @Test
    void aivenServiceUriIsConvertedToJdbc() {
        Map<String, Object> p = DatabaseUrlEnvironmentPostProcessorAccess.convert(
                "  mysql://avnadmin:Ab%40c+1@mysql-abc.aivencloud.com:24567/defaultdb?ssl-mode=REQUIRED \n");
        assertEquals("jdbc:mysql://mysql-abc.aivencloud.com:24567/defaultdb?useUnicode=true&characterEncoding=UTF-8"
                + "&serverTimezone=Asia/Ho_Chi_Minh&sslMode=REQUIRED", p.get("spring.datasource.url"));
        assertEquals("avnadmin", p.get("spring.datasource.username"));
        assertEquals("Ab@c+1", p.get("spring.datasource.password"));
    }

    @Test
    void jdbcUrlIsKeptButTrimmed() {
        assertTrue(DatabaseUrlEnvironmentPostProcessorAccess.convert("jdbc:mysql://h:1/db").isEmpty());
        assertEquals("jdbc:mysql://h:1/db",
                DatabaseUrlEnvironmentPostProcessorAccess.convert(" jdbc:mysql://h:1/db ").get("spring.datasource.url"));
    }
}
