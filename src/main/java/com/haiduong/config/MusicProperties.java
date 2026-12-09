package com.haiduong.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Cấu hình nhạc nền (app.music.*).
 *
 * @param src   đường dẫn file nhạc trong thư mục static (vd: /audio/nhac-hai-duong.mp3) hoặc link https://
 * @param title tên bài hát hiển thị trên trình phát
 */
@ConfigurationProperties(prefix = "app.music")
public record MusicProperties(String src, String title) {
}
