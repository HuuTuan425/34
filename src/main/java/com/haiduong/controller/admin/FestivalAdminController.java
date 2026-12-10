package com.haiduong.controller.admin;

import com.haiduong.model.Festival;
import com.haiduong.service.FestivalService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

import static com.haiduong.controller.admin.ContentAdminController.Field.text;

/** Quản trị: Lễ hội. */
@Controller
@RequestMapping("/admin/le-hoi")
public class FestivalAdminController extends ContentAdminController<Festival> {

    private final FestivalService service;

    public FestivalAdminController(FestivalService service) {
        this.service = service;
    }

    @Override protected String label() { return "Lễ hội"; }
    @Override protected String basePath() { return "/admin/le-hoi"; }
    @Override protected String titleField() { return "name"; }
    @Override protected String titleOf(Festival x) { return x.getName(); }
    @Override protected List<Festival> findAll() { return service.getFestivals(); }
    @Override protected Optional<Festival> findById(Long id) { return service.find(id); }
    @Override protected Festival save(Festival x) { return service.save(x); }
    @Override protected void delete(Long id) { service.delete(id); }
    @Override protected Festival blank() { return new Festival(); }

    @Override protected Row toRow(Festival f) {
        return new Row(f.getId(), f.getName(), joinNonNull(f.getTimeLabel(), f.getLocation()), "/le-hoi#le-hoi-" + f.getId());
    }

    @Override protected List<Field> fields() {
        return List.of(
                text("name", "Tên lễ hội", true),
                new Field("timeLabel", "Thời gian", "text", false, "Ví dụ: 14 – 23 tháng Giêng (âm lịch)"),
                new Field("lunarMonth", "Tháng âm lịch chính (1–12)", "number", false, "Dùng để xếp lễ hội theo lịch trong năm"),
                text("location", "Nơi tổ chức", false),
                new Field("description", "Giới thiệu", "textarea", false, null),
                new Field("siteUrl", "Liên kết điểm du lịch", "text", false, "Ví dụ /du-lich/30001 (bỏ trống nếu không có)"),
                new Field("imageUrl", "Ảnh", "image", false, null),
                new Field("imageCredit", "Ghi công ảnh", "text", false, "Tác giả và giấy phép"),
                new Field("source", "Nguồn thông tin về thời gian", "text", false, null));
    }
}
