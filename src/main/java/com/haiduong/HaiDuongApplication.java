package com.haiduong;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication
@ConfigurationPropertiesScan
// music.properties đọc bằng UTF-8 (application.properties mặc định đọc ISO-8859-1, làm hỏng chữ có dấu)
@PropertySource(value = "classpath:music.properties", encoding = "UTF-8")
public class HaiDuongApplication {

    public static void main(String[] args) {
        SpringApplication.run(HaiDuongApplication.class, args);
    }
}
