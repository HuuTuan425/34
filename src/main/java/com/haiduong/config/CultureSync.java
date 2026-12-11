package com.haiduong.config;

import com.haiduong.repository.PersonRepository;
import com.haiduong.repository.SpecialtyRepository;
import com.haiduong.repository.TouristSiteRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;

/**
 * Bổ sung ảnh minh hoạ (Wikimedia Commons, giấy phép tự do) và toạ độ bản đồ cho đặc sản,
 * điểm du lịch, nhân vật. Chạy mỗi lần khởi động nhưng CHỈ điền vào ô còn trống,
 * nên không ghi đè nội dung quản trị viên đã sửa.
 */
@Component
public class CultureSync {

    record Img(String url, String credit) {
    }

    static final Map<String, Img> SITE_IMAGES = Map.ofEntries(
            Map.entry("Khu di tích Côn Sơn – Kiếp Bạc", new Img("/img/anh/site-con-son.jpg", "Ảnh: Chitto – CC BY-SA 3.0, Wikimedia Commons")),
            Map.entry("Đền thờ Chu Văn An (núi Phượng Hoàng)", new Img("/img/anh/site-den-chu-van-an.jpg", "Ảnh: Hoangkid (talk) – CC BY 3.0, Wikimedia Commons")),
            Map.entry("Văn Miếu Mao Điền", new Img("/img/anh/site-van-mieu-mao-dien.jpg", "Ảnh: Viethavvh at Vietnamese Wikipedia – CC BY-SA 3.0, Wikimedia Commons")),
            Map.entry("Chùa Thanh Mai", new Img("/img/anh/site-chua-thanh-mai.jpg", "Ảnh: Đặng Thái Hoàng – CC BY-SA 3.0, Wikimedia Commons")),
            Map.entry("Làng gốm Chu Đậu", new Img("/img/anh/site-gom-chu-dau.jpg", "Ảnh: Bình Giang – Public domain, Wikimedia Commons")),
            Map.entry("Làng cổ Mộ Trạch", new Img("/img/anh/site-mo-trach.jpg", "Ảnh: Viethavvh at vi.wikipedia – Public domain, Wikimedia Commons")),
            Map.entry("Hồ Bạch Đằng", new Img("/img/anh/site-ho-bach-dang.jpg", "Ảnh: 8x-greenbus (thảo luận) – CC BY-SA 3.0, Wikimedia Commons")),
            Map.entry("Đền Cao An Phụ", new Img("/img/anh/site-den-cao-an-phu.png", null)),
            Map.entry("Đảo Cò Chi Lăng Nam", new Img("/img/anh/site-dao-co.jpg", "Ảnh: THÀNH HAI DƯƠNG – CC BY-SA 4.0, Wikimedia Commons"))
    );

    static final Map<String, Img> SPECIALTY_IMAGES = Map.ofEntries(
            Map.entry("Bánh đậu xanh", new Img("/img/anh/spec-banh-dau-xanh.jpg", "Ảnh: MrMaThaMi – CC BY-SA 4.0, Wikimedia Commons")),
            Map.entry("Vải thiều Thanh Hà", new Img("/img/anh/spec-vai-thieu.jpg", "Ảnh: Khaivuhd (thảo luận) – CC BY-SA 3.0, Wikimedia Commons")),
            Map.entry("Rươi và chả rươi Tứ Kỳ", new Img("/img/anh/spec-cha-ruoi.jpg", "Ảnh: Viethavvh at vi.wikipedia – Public domain, Wikimedia Commons")),
            Map.entry("Bánh gai Ninh Giang", new Img("/img/anh/spec-banh-gai.jpg", "Ảnh minh hoạ bánh gai: Lionel Ng from Singapore – CC BY-SA 2.0, Wikimedia Commons")),
            Map.entry("Rượu Phú Lộc", new Img("/img/anh/spec-ruou-phu-loc.jpg", "Ảnh: Viethavvh at vi.wikipedia – Public domain, Wikimedia Commons"))
    );

    static final Map<String, Img> PERSON_IMAGES = Map.ofEntries(
            Map.entry("Hưng Đạo Đại Vương Trần Quốc Tuấn", new Img("/img/anh/person-tran-hung-dao.jpg", "Ảnh: Khangoii – CC BY-SA 4.0, Wikimedia Commons")),
            Map.entry("Mạc Đĩnh Chi", new Img("/img/anh/person-mac-dinh-chi.jpg", "Ảnh: Phương Huy – CC BY-SA 4.0, Wikimedia Commons")),
            Map.entry("Chu Văn An", new Img("/img/anh/person-chu-van-an.jpg", "Ảnh: Jean-Pierre Dalbéra from Paris, France – CC BY 2.0, Wikimedia Commons")),
            Map.entry("Nguyễn Trãi", new Img("/img/anh/person-nguyen-trai.jpg", "Ảnh: Không rõ tác giả – Public domain, Wikimedia Commons")),
            Map.entry("Vũ Hữu", new Img("/img/anh/person-vu-huu.jpg", "Ảnh: Jason.vungtau – CC BY-SA 4.0, Wikimedia Commons")),
            Map.entry("Phạm Đình Hổ", new Img("/img/anh/person-pham-dinh-ho.jpg", "Ảnh: Trung Nam – Public domain, Wikimedia Commons")),
            Map.entry("Yết Kiêu", new Img("/img/anh/person-yet-kieu.jpg", "Ban thờ Yết Kiêu (trái) và Dã Tượng tại đền thờ Đức Thánh Trần, TP.HCM. Ảnh: Phương Huy – CC BY-SA 4.0, Wikimedia Commons")),
            Map.entry("Lê Thanh Nghị", new Img("/img/anh/person-le-thanh-nghi.jpg",
                    "Đoàn đại biểu kinh tế Chính phủ VNDCCH do Lê Thanh Nghị dẫn đầu đến Romania. Ảnh: Fototeca online a comunismului românesc (fototeca.iiccr.ro) – Attribution, Wikimedia Commons")),
            Map.entry("Nguyễn Lương Bằng", new Img("/img/anh/person-nguyen-luong-bang.jpg", "Ảnh: Cầm Thị May - Phòng Giáo dục Truyền thông – Public domain, Wikimedia Commons"))
    );

    /** Toạ độ (OpenStreetMap / Wikipedia). Điểm không rõ vị trí thì không đặt lên bản đồ. */
    static final Map<String, double[]> SITE_COORDS = Map.ofEntries(
            Map.entry("Khu di tích Côn Sơn – Kiếp Bạc", new double[]{21.1505, 106.3821}),
            Map.entry("Đền thờ Chu Văn An (núi Phượng Hoàng)", new double[]{21.1276, 106.3591}),
            Map.entry("Văn Miếu Mao Điền", new double[]{20.935, 106.1861}),
            Map.entry("Động Kính Chủ", new double[]{21.032, 106.5081}),
            Map.entry("Chùa Thanh Mai", new double[]{21.2175, 106.4632}),
            Map.entry("Đền Bia – Tuệ Tĩnh", new double[]{20.9779, 106.2534}),
            Map.entry("Hồ Bạch Đằng", new double[]{20.9419, 106.3385}),
            Map.entry("Đền Cao An Phụ", new double[]{21.0142, 106.4927}),
            Map.entry("Đảo Cò Chi Lăng Nam", new double[]{20.7144, 106.2272})
    );

    private static final java.util.Set<String> EAT_IN_PLACE = java.util.Set.of(
            "Rươi và chả rươi Tứ Kỳ", "Gà đồi Chí Linh");

    private final TouristSiteRepository siteRepo;
    private final SpecialtyRepository specialtyRepo;
    private final PersonRepository personRepo;

    public CultureSync(TouristSiteRepository siteRepo, SpecialtyRepository specialtyRepo, PersonRepository personRepo) {
        this.siteRepo = siteRepo;
        this.specialtyRepo = specialtyRepo;
        this.personRepo = personRepo;
    }

    /** Ghi nguồn của các file ảnh cũ đã được thay bằng ảnh khác cùng đường dẫn. */
    private static final Set<String> OLD_CREDITS = Set.of(
            "Ảnh minh hoạ bánh gai: Phó Nháy – Public domain, Wikimedia Commons");

    @Transactional
    public void sync() {
        for (var s : siteRepo.findAll()) {
            Img img = SITE_IMAGES.get(s.getName());
            if (img != null && s.getImageUrl() == null) {
                s.setImageUrl(img.url());
                s.setImageCredit(img.credit());
            } else if (img != null && img.url().equals(s.getImageUrl()) && s.getImageCredit() == null) {
                // Ảnh đã gán từ bản cũ nhưng thiếu ghi nguồn → bổ sung
                s.setImageCredit(img.credit());
            }
            double[] c = SITE_COORDS.get(s.getName());
            if (c != null && s.getLat() == null && s.getLng() == null) {
                s.setLat(c[0]);
                s.setLng(c[1]);
            }
        }
        for (var s : specialtyRepo.findAll()) {
            if (s.getSouvenir() == null) {
                // Món ăn phải thưởng thức tại chỗ; còn lại là quà mang về
                s.setSouvenir(!EAT_IN_PLACE.contains(s.getName()));
            }
            Img img = SPECIALTY_IMAGES.get(s.getName());
            if (img != null && s.getImageUrl() == null) {
                s.setImageUrl(img.url());
                s.setImageCredit(img.credit());
            } else if (img != null && img.url().equals(s.getImageUrl())
                    && (s.getImageCredit() == null || OLD_CREDITS.contains(s.getImageCredit()))) {
                // Ảnh đã gán từ bản cũ nhưng thiếu ghi nguồn, hoặc file ảnh đã được thay → cập nhật ghi nguồn
                s.setImageCredit(img.credit());
            }
        }
        for (var p : personRepo.findAll()) {
            Img img = PERSON_IMAGES.get(p.getName());
            if (img != null && p.getImageUrl() == null) {
                p.setImageUrl(img.url());
                p.setImageCredit(img.credit());
            } else if (img != null && img.url().equals(p.getImageUrl()) && p.getImageCredit() == null) {
                // Ảnh đã gán từ bản cũ nhưng thiếu ghi nguồn → bổ sung
                p.setImageCredit(img.credit());
            }
        }
    }
}
