package com.haiduong.controller.admin;

import com.haiduong.model.Specialty;
import com.haiduong.service.CultureService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

import static com.haiduong.controller.admin.ContentAdminController.Field.text;

/** Quản trị: Đặc sản. */
@Controller
@RequestMapping("/admin/dac-san")
public class SpecialtyAdminController extends ContentAdminController<Specialty> {

    private final CultureService service;

    public SpecialtyAdminController(CultureService service) {
        this.service = service;
    }

    @Override protected String label() { return "Đặc sản"; }
    @Override protected String basePath() { return "/admin/dac-san"; }
    @Override protected String titleField() { return "name"; }
    @Override protected String titleOf(Specialty x) { return x.getName(); }
    @Override protected List<Specialty> findAll() { return service.getSpecialties(); }
    @Override protected Optional<Specialty> findById(Long id) { return service.findSpecialty(id); }
    @Override protected Specialty save(Specialty x) { return service.save(x); }
    @Override protected void delete(Long id) { service.deleteSpecialty(id); }

    @Override protected Specialty blank() { return new Specialty(null, null, null, null); }

    @Override protected Row toRow(Specialty s) {
        return new Row(s.getId(), s.getName(), s.getOrigin(), "/dac-san/" + s.getId());
    }

    @Override protected List<Field> fields() {
        return List.of(
                text("name", "Tên đặc sản", true),
                text("origin", "Nơi sản xuất / huyện", false),
                new Field("icon", "Biểu tượng (emoji)", "text", false, "Hiện khi chưa có ảnh, ví dụ 🍒"),
                new Field("souvenir", "Đặc sản mua về làm quà", "checkbox", false,
                        "Bỏ chọn nếu là món ăn thưởng thức tại chỗ (ví dụ chả rươi)"),
                new Field("description", "Mô tả", "textarea", false, null),
                new Field("imageUrl", "Ảnh", "image", false,
                        "Link ảnh https://... hoặc đường dẫn trong web, ví dụ /img/anh/ten-anh.jpg"),
                new Field("imageCredit", "Ghi công ảnh", "text", false,
                        "Tác giả và giấy phép, ví dụ: Ảnh: Nguyễn Văn A – CC BY-SA 4.0"));
    }
}
