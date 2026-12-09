package com.haiduong.controller;

import com.haiduong.config.MusicProperties;
import com.haiduong.config.VideoProperties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Thêm dữ liệu dùng chung cho mọi trang (quyền quản trị, nhạc nền, video bài hát). */
@ControllerAdvice
public class GlobalModelAdvice {

    private final MusicProperties music;
    private final boolean musicAvailable;
    private final VideoProperties video;

    public GlobalModelAdvice(MusicProperties music, VideoProperties video) {
        this.music = music;
        this.musicAvailable = isAvailable(music.src());
        this.video = video;
    }

    /** true nếu người đang xem là quản trị viên → hiện nút Thêm/Xoá, thanh quản trị. */
    @ModelAttribute("isAdmin")
    public boolean isAdmin(Authentication auth) {
        return auth != null && !(auth instanceof AnonymousAuthenticationToken) && auth.isAuthenticated()
                && auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    /** Tên tài khoản đang đăng nhập (null nếu là khách). */
    @ModelAttribute("currentUser")
    public String currentUser(Authentication auth) {
        return isAdmin(auth) ? auth.getName() : null;
    }

    /** Video bài hát; null nếu chưa dán link YouTube hợp lệ. */
    @ModelAttribute("video")
    public VideoProperties video() {
        return video.youtubeId() != null ? video : null;
    }

    @ModelAttribute("music")
    public MusicProperties music() {
        return musicAvailable ? music : null;
    }

    private static boolean isAvailable(String src) {
        if (src == null || src.isBlank()) {
            return false;
        }
        if (src.startsWith("http://") || src.startsWith("https://")) {
            return true;
        }
        // File nằm trong src/main/resources/static
        return new ClassPathResource("static/" + src.replaceFirst("^/", "")).exists();
    }
}
