package com.haiduong.controller;

import com.haiduong.config.MusicProperties;
import com.haiduong.config.VideoProperties;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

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

    /** Địa chỉ gốc của web (https://...) – dùng cho thẻ chia sẻ Facebook/Zalo (Open Graph). */
    @ModelAttribute("baseUrl")
    public String baseUrl() {
        return ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
    }

    /** Địa chỉ đầy đủ của trang đang xem (không kèm tham số). */
    @ModelAttribute("currentUrl")
    public String currentUrl() {
        return ServletUriComponentsBuilder.fromCurrentRequestUri().replaceQuery(null).toUriString();
    }

    /** Đường dẫn trang đang xem (VD: /huyen/thanh-ha) – để form góp ý biết người xem đang ở trang nào. */
    @ModelAttribute("currentPath")
    public String currentPath(jakarta.servlet.http.HttpServletRequest request) {
        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        return uri.startsWith(ctx) ? uri.substring(ctx.length()) : uri;
    }

    /** Mô tả + ảnh chia sẻ mặc định cho các trang danh sách (trang chi tiết tự đặt riêng). */
    private record Share(String description, String image) {}

    private static final java.util.Map<String, Share> SHARES = java.util.Map.ofEntries(
            java.util.Map.entry("/", new Share("Giới thiệu tỉnh Hải Dương – xứ Đông: di tích Côn Sơn – Kiếp Bạc, đặc sản, lễ hội, "
                    + "làng nghề, 12 huyện, thị xã, thành phố và nhân vật tiêu biểu.", "/img/anh/site-con-son.jpg")),
            java.util.Map.entry("/tong-quan", new Share("Tổng quan tỉnh Hải Dương trước sáp nhập: diện tích, dân số, "
                    + "đơn vị hành chính, vị trí và nguồn số liệu.", null)),
            java.util.Map.entry("/dia-ly", new Share("Địa lý tỉnh Hải Dương: vị trí, địa hình đồi núi và đồng bằng, sông ngòi, khí hậu.", null)),
            java.util.Map.entry("/lich-su", new Share("Các mốc lịch sử của xứ Đông – Hải Dương từ thời dựng nước đến nay.",
                    "/img/anh/site-van-mieu-mao-dien.jpg")),
            java.util.Map.entry("/huyen", new Share("12 huyện, thị xã, thành phố của Hải Dương: lịch sử, văn hoá, đơn vị hành chính, trường học.", null)),
            java.util.Map.entry("/dac-san", new Share("Đặc sản Hải Dương: bánh đậu xanh, vải thiều Thanh Hà, bánh gai Ninh Giang, "
                    + "chả rươi Tứ Kỳ… – món làm quà và món ngon nên thử.", "/img/anh/spec-banh-dau-xanh.jpg")),
            java.util.Map.entry("/du-lich", new Share("Điểm du lịch Hải Dương: di tích, đền chùa, làng nghề, làng cổ, danh thắng – kèm bản đồ.",
                    "/img/anh/site-den-chu-van-an.jpg")),
            java.util.Map.entry("/nhan-vat", new Share("Nhân vật tiêu biểu của xứ Đông: Trần Hưng Đạo, Chu Văn An, Nguyễn Trãi, "
                    + "Mạc Đĩnh Chi, Tuệ Tĩnh…", "/img/anh/person-chu-van-an.jpg")),
            java.util.Map.entry("/truong-hoc", new Share("Tra cứu trường THPT, THCS, tiểu học ở Hải Dương theo huyện, loại hình.", null)),
            java.util.Map.entry("/thu-vien-anh", new Share(null, "/img/anh/site-chua-thanh-mai.jpg")),
            java.util.Map.entry("/le-hoi", new Share(null, "/img/anh/site-con-son.jpg")));

    @ModelAttribute("pageDescription")
    public String defaultDescription(jakarta.servlet.http.HttpServletRequest request) {
        Share s = SHARES.get(currentPath(request));
        return s != null ? s.description() : null;
    }

    @ModelAttribute("pageImage")
    public String defaultImage(jakarta.servlet.http.HttpServletRequest request) {
        Share s = SHARES.get(currentPath(request));
        return s != null ? s.image() : null;
    }

    /** Trang tiếng Anh tương ứng với trang đang xem (nút EN trên thanh menu). */
    @ModelAttribute("enUrl")
    public String enUrl(jakarta.servlet.http.HttpServletRequest request) {
        String path = currentPath(request);
        if (path.equals("/huyen")) {
            return "/en/districts";
        }
        if (path.startsWith("/huyen/")) {
            String slug = path.substring("/huyen/".length());
            return EnglishContent.district(slug).isPresent() ? "/en/districts/" + slug : "/en/districts";
        }
        if (path.equals("/nhan-vat") || path.startsWith("/nhan-vat/")) {
            return "/en/people";
        }
        if (path.equals("/lich-su")) {
            return "/en/history";
        }
        return "/en";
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
