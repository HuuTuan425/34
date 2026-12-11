package com.haiduong.config;

import com.haiduong.model.Festival;
import com.haiduong.model.TouristSite;
import com.haiduong.repository.FestivalRepository;
import com.haiduong.repository.TouristSiteRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Nạp danh sách lễ hội ban đầu (chỉ khi bảng còn trống, để không ghi đè sửa đổi của quản trị viên).
 * Thời gian ghi theo nguồn báo chí đã dẫn; ngày cụ thể mỗi năm do ban tổ chức thông báo.
 */
@Component
public class FestivalSync {

    private final FestivalRepository festivalRepository;
    private final TouristSiteRepository siteRepository;

    public FestivalSync(FestivalRepository festivalRepository, TouristSiteRepository siteRepository) {
        this.festivalRepository = festivalRepository;
        this.siteRepository = siteRepository;
    }

    @Transactional
    public void sync() {
        if (festivalRepository.count() == 0) {
            seed();
        }
        addMissing();
        fixDenCao();
    }

    /** Lễ hội bổ sung sau: chỉ thêm nếu chưa có lễ hội cùng tên. */
    private void addMissing() {
        java.util.Set<String> names = new java.util.HashSet<>();
        festivalRepository.findAll().forEach(f -> names.add(f.getName()));
        if (!names.contains("Lễ khai bút đầu xuân đền Chu Văn An")) {
            add("Lễ khai bút đầu xuân đền Chu Văn An", "Mùng 6 tháng Giêng; tưởng niệm ngày mất thầy Chu Văn An vào tháng Mười một (âm lịch)", 1,
                    "Đền thờ Chu Văn An, núi Phượng Hoàng, TP Chí Linh",
                    "Đầu xuân, đền thờ thầy giáo Chu Văn An tổ chức lễ khai bút: dâng hương, cho chữ, khai hội sách. "
                            + "Học sinh, sinh viên và phụ huynh khắp nơi về xin chữ, cầu học hành tấn tới. "
                            + "Cuối năm có lễ dâng hương tưởng niệm ngày mất của thầy.",
                    "Đền thờ Chu Văn An (núi Phượng Hoàng)", "/img/anh/site-den-chu-van-an.jpg",
                    "Ảnh: Hoangkid (talk) – CC BY 3.0, Wikimedia Commons",
                    "Báo Nhân Dân, Đại Đoàn Kết: lễ khai bút thường tổ chức ngày mùng 6 tháng Giêng.");
        }
        if (!names.contains("Lễ hội truyền thống đình Trịnh Xuyên")) {
            add("Lễ hội truyền thống đình Trịnh Xuyên", "Khoảng 9 – 12 tháng Hai (âm lịch)", 2,
                    "Đình Trịnh Xuyên, xã Nghĩa An, huyện Ninh Giang",
                    "Đình thờ Thành hoàng làng là Vũ Đức Phong, vị tướng thời Trần. Lễ hội gồm lễ rước, tế, dâng hương "
                            + "và nhiều trò chơi dân gian; được ghi danh Di sản văn hoá phi vật thể quốc gia.",
                    null, null, null,
                    "Báo chí năm 2025: lễ hội diễn ra 8 – 11/3/2025 (9 – 12 tháng Hai âm lịch).");
        }
        if (!names.contains("Lễ hội chùa Thanh Mai")) {
            add("Lễ hội chùa Thanh Mai", "Mùng 1 – 3 tháng Ba (âm lịch)", 3,
                    "Chùa Thanh Mai, TP Chí Linh",
                    "Lễ hội tưởng niệm ngày viên tịch của Đệ Nhị Tổ Thiền phái Trúc Lâm Pháp Loa, "
                            + "với các nghi lễ Phật giáo truyền thống và trò chơi dân gian giữa vùng núi rừng Thanh Mai.",
                    "Chùa Thanh Mai", "/img/anh/site-chua-thanh-mai.jpg",
                    "Ảnh: Đặng Thái Hoàng – CC BY-SA 3.0, Wikimedia Commons",
                    "Báo Lao Động, 2026: lễ hội diễn ra từ mùng 1 đến mùng 3 tháng Ba âm lịch.");
        }
        if (!names.contains("Lễ hội đền – đình Sượt")) {
            add("Lễ hội đền – đình Sượt", "Khoảng mùng 10 – 12 tháng Ba (âm lịch)", 3,
                    "Đền – đình Sượt, phường Thanh Bình, TP Hải Dương",
                    "Lễ hội thờ Đức Đại vương Vũ Hựu, nổi bật với trò đánh Bệt (đánh hổ) mang tinh thần thượng võ. "
                            + "Được ghi danh Di sản văn hoá phi vật thể quốc gia năm 2020.",
                    null, null, null,
                    "Cục Di sản văn hoá (dsvh.gov.vn); Báo Hải Dương.");
        }
        if (!names.contains("Lễ hội nghè – chùa Gia Cốc")) {
            add("Lễ hội nghè – chùa Gia Cốc", "Khoảng mùng 10 tháng Ba (âm lịch)", 3,
                    "Nghè – chùa Gia Cốc, xã Tứ Cường, huyện Thanh Miện",
                    "Tưởng nhớ Thái sư Lê Trung Hoa thời Lý, được nhân dân tôn làm Thành hoàng làng. "
                            + "Lễ hội có lễ tế, lễ rước Thành hoàng và các trò chơi dân gian truyền thống.",
                    null, null, null,
                    "Báo Hải Dương, Mekong ASEAN: lễ hội khoảng mùng 10 – 12 tháng Ba âm lịch.");
        }
        if (!names.contains("Lễ hội đền thờ Khúc Thừa Dụ")) {
            add("Lễ hội đền thờ Khúc Thừa Dụ", "Khoảng cuối tháng 8 – đầu tháng 9 (dương lịch)", 7,
                    "Đền thờ Khúc Thừa Dụ, xã Kiến Quốc, huyện Ninh Giang",
                    "Lễ hội tưởng niệm ngày mất của Khúc Thừa Dụ – người mở đầu thời kỳ tự chủ của dân tộc (năm 905). "
                            + "Phần lễ có dâng hương, tế lễ; phần hội có các hoạt động văn hoá, thể thao truyền thống.",
                    null, null, null,
                    "Báo chí năm 2024 – 2026: lễ hội năm 2026 diễn ra 31/8 – 2/9 (dương lịch).");
        }
        if (!names.contains("Lễ hội đền Quát (đền thờ Yết Kiêu)")) {
            add("Lễ hội đền Quát (đền thờ Yết Kiêu)", "Khoảng 14 – 16 tháng Tám (âm lịch)", 8,
                    "Đền Quát, xã Yết Kiêu, huyện Gia Lộc",
                    "Lễ hội mùa thu tưởng niệm danh tướng Yết Kiêu – gia tướng của Hưng Đạo Đại Vương, "
                            + "người có công lớn trong kháng chiến chống Nguyên Mông. Có lễ rước, tế và các trò chơi dân gian.",
                    null, "/img/anh/person-yet-kieu.jpg",
                    "Ban thờ Yết Kiêu (trái) và Dã Tượng tại đền thờ Đức Thánh Trần, TP.HCM. Ảnh: Phương Huy – CC BY-SA 4.0, Wikimedia Commons",
                    "Báo chí năm 2025: khai hội ngày 14 tháng Tám âm lịch (5/10/2025).");
        }
    }

    /** Sửa thời gian hội đền Cao theo tư liệu: chính hội ngày mất An Sinh Vương (1 tháng Tư âm lịch). */
    private void fixDenCao() {
        festivalRepository.findAll().stream()
                .filter(f -> "Lễ hội đền Cao An Phụ".equals(f.getName())
                        && "Mùa xuân, dịp đầu năm (âm lịch)".equals(f.getTimeLabel()))
                .forEach(f -> {
                    f.setTimeLabel("Từ 29 tháng Ba, chính hội ngày 1 tháng Tư (âm lịch) – ngày mất An Sinh Vương Trần Liễu");
                    f.setLunarMonth(4);
                    f.setSource("Báo Đại Đoàn Kết: hội bắt đầu từ 29 tháng Ba, chính hội ngày 1 tháng Tư âm lịch.");
                });
    }

    private void seed() {
        add("Lễ hội mùa xuân Côn Sơn – Kiếp Bạc", "Khoảng 14 – 23 tháng Giêng (âm lịch)", 1,
                "Khu di tích Côn Sơn – Kiếp Bạc, TP Chí Linh",
                "Mở đầu bằng lễ cáo yết xin phép mở hội tại đền Kiếp Bạc, sau đó là lễ khai hội tại Côn Sơn. "
                        + "Phần lễ gồm lễ tế trên núi Ngũ Nhạc, lễ giỗ Đệ Tam Tổ Trúc Lâm Huyền Quang, lễ Mông Sơn thí thực, "
                        + "lễ rước nước, rước và dâng bánh chưng, bánh giầy. Phần hội có thi gói bánh chưng, đấu vật, "
                        + "cờ tướng, pháo đất.",
                "Khu di tích Côn Sơn – Kiếp Bạc", "/img/anh/site-con-son.jpg",
                "Ảnh: Chitto – CC BY-SA 3.0, Wikimedia Commons",
                "Báo Nhân Dân, 10/02/2025: lễ hội năm 2025 diễn ra 11 – 20/2/2025 (14 – 23 tháng Giêng).");
        add("Lễ hội đền Cao An Phụ", "Mùa xuân, dịp đầu năm (âm lịch)", 1,
                "Đền Cao, núi An Phụ, thị xã Kinh Môn",
                "Đền Cao thờ An Sinh Vương Trần Liễu, thân phụ của Hưng Đạo Đại Vương Trần Quốc Tuấn. "
                        + "Dịp đầu xuân, đông đảo người dân và du khách lên núi An Phụ dâng hương, vãn cảnh.",
                "Đền Cao An Phụ", "/img/anh/site-den-cao-an-phu.png", null,
                "Ngày cụ thể do ban quản lý di tích thông báo hằng năm.");
        add("Lễ hội Văn Miếu Mao Điền", "Đầu xuân (tháng Giêng – tháng Hai âm lịch)", 2,
                "Văn Miếu Mao Điền, huyện Cẩm Giàng",
                "Văn Miếu Mao Điền thờ Khổng Tử và tôn vinh Chu Văn An cùng các danh nho xứ Đông. "
                        + "Đầu năm có lễ dâng hương, khai bút, xin chữ; trước các kỳ thi, nhiều học sinh và phụ huynh "
                        + "đến dâng hương cầu học hành đỗ đạt.",
                "Văn Miếu Mao Điền", "/img/anh/site-van-mieu-mao-dien.jpg",
                "Ảnh: Viethavvh at Vietnamese Wikipedia – CC BY-SA 3.0, Wikimedia Commons",
                "Ngày cụ thể do ban quản lý di tích thông báo hằng năm.");
        add("Lễ hội đền Tranh", "Khai hội ngày 10 tháng Hai; kỳ hội thu tháng Tám; Tiệc Quan 25 tháng Năm (âm lịch)", 2,
                "Đền Tranh, huyện Ninh Giang",
                "Đền Tranh bên sông Luộc thờ Quan lớn Tuần Tranh, là một trong những ngôi đền nổi tiếng "
                        + "của tín ngưỡng thờ Mẫu vùng đồng bằng Bắc Bộ. Mỗi năm có hai kỳ lễ hội chính vào tháng Hai "
                        + "và tháng Tám âm lịch, cùng ngày Tiệc Quan 25 tháng Năm.",
                null, null, null,
                "Báo chí năm 2025 – 2026: lễ khai hội vào ngày 10 tháng Hai âm lịch.");
        add("Lễ hội mùa thu Côn Sơn – Kiếp Bạc", "Khoảng 10 – 20 tháng Tám (âm lịch)", 8,
                "Khu di tích Côn Sơn – Kiếp Bạc, TP Chí Linh",
                "Gắn với ngày giỗ Hưng Đạo Đại Vương Trần Quốc Tuấn (20 tháng Tám âm lịch). Có lễ khai ấn tại đền Kiếp Bạc, "
                        + "lễ hội quân và hội hoa đăng trên sông Lục Đầu, lễ cầu an, diễn xướng hầu Thánh, "
                        + "lễ rước và tế giỗ Đức Thánh Trần.",
                "Khu di tích Côn Sơn – Kiếp Bạc", "/img/anh/person-tran-hung-dao.jpg",
                "Ảnh: Khangoii – CC BY-SA 4.0, Wikimedia Commons",
                "Báo Nhân Dân, 11/08/2023: lễ hội năm 2023 diễn ra 24/9 – 4/10 (10 – 20 tháng Tám).");
    }

    private void add(String name, String time, int month, String location, String description, String siteName,
                     String imageUrl, String imageCredit, String source) {
        Festival f = new Festival(name, time, month, location, description);
        if (siteName != null) {
            siteRepository.findAll().stream().filter(s -> siteName.equals(s.getName())).findFirst()
                    .map(TouristSite::getId).ifPresent(id -> f.setSiteUrl("/du-lich/" + id));
        }
        f.setImageUrl(imageUrl);
        f.setImageCredit(imageCredit);
        f.setSource(source);
        festivalRepository.save(f);
    }
}
