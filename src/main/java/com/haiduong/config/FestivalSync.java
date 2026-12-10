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
        if (festivalRepository.count() > 0) {
            return;
        }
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
