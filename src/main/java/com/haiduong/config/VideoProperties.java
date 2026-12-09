package com.haiduong.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Video bài hát nhúng từ YouTube (app.video.*).
 *
 * @param url   link YouTube (watch?v=, youtu.be/, embed/, shorts/) hoặc mã video 11 ký tự
 * @param title tên bài hát hiển thị trên trang
 */
@ConfigurationProperties(prefix = "app.video")
public record VideoProperties(String url, String title) {

    private static final Pattern ID = Pattern.compile("^[A-Za-z0-9_-]{11}$");
    private static final Pattern IN_URL = Pattern.compile(
            "(?:youtu\\.be/|[?&]v=|/embed/|/shorts/|/live/)([A-Za-z0-9_-]{11})");

    /** Mã video YouTube, hoặc null nếu chưa cấu hình / link không hợp lệ. */
    public String youtubeId() {
        if (url == null || url.isBlank()) {
            return null;
        }
        String s = url.trim();
        if (ID.matcher(s).matches()) {
            return s;
        }
        Matcher m = IN_URL.matcher(s);
        return m.find() ? m.group(1) : null;
    }
}
