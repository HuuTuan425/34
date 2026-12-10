package com.haiduong.controller.admin;

import com.haiduong.model.TouristSite;
import com.haiduong.service.CultureService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

import static com.haiduong.controller.admin.ContentAdminController.Field.text;

/** Quản trị: Điểm du lịch. */
@Controller
@RequestMapping("/admin/du-lich")
public class TouristSiteAdminController extends ContentAdminController<TouristSite> {

    private final CultureService service;

    public TouristSiteAdminController(CultureService service) {
        this.service = service;
    }

    @Override protected String label() { return "Điểm du lịch"; }
    @Override protected String basePath() { return "/admin/du-lich"; }
    @Override protected String titleField() { return "name"; }
    @Override protected String titleOf(TouristSite x) { return x.getName(); }
    @Override protected List<TouristSite> findAll() { return service.getTouristSites(); }
    @Override protected Optional<TouristSite> findById(Long id) { return service.findSite(id); }
    @Override protected TouristSite save(TouristSite x) { return service.save(x); }
    @Override protected void delete(Long id) { service.deleteSite(id); }

    @Override protected TouristSite blank() { return new TouristSite(null, null, null, null); }

    @Override protected Row toRow(TouristSite s) {
        return new Row(s.getId(), s.getName(), joinNonNull(s.getCategory(), s.getLocation()), "/du-lich/" + s.getId());
    }

    @Override protected List<Field> fields() {
        return List.of(
                text("name", "Tên điểm du lịch", true),
                text("location", "Địa điểm (huyện / thành phố)", false),
                new Field("category", "Loại hình", "text", false, "Ví dụ: Di tích lịch sử, Tâm linh, Sinh thái, Làng nghề"),
                new Field("description", "Giới thiệu", "textarea", false, null),
                new Field("lat", "Vĩ độ", "decimal", false, "Để đặt lên bản đồ, ví dụ 21.1505 (bỏ trống nếu không rõ)"),
                new Field("lng", "Kinh độ", "decimal", false, "Ví dụ 106.3821"),
                new Field("imageUrl", "Ảnh (đường dẫn)", "url", false,
                        "Link ảnh https://... hoặc đường dẫn trong web, ví dụ /img/anh/ten-anh.jpg"),
                new Field("imageCredit", "Ghi công ảnh", "text", false,
                        "Tác giả và giấy phép, ví dụ: Ảnh: Nguyễn Văn A – CC BY-SA 4.0"));
    }
}
