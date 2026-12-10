package com.haiduong.controller.admin;

import com.haiduong.model.Person;
import com.haiduong.service.CultureService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

import static com.haiduong.controller.admin.ContentAdminController.Field.text;

/** Quản trị: Nhân vật. */
@Controller
@RequestMapping("/admin/nhan-vat")
public class PersonAdminController extends ContentAdminController<Person> {

    private final CultureService service;

    public PersonAdminController(CultureService service) {
        this.service = service;
    }

    @Override protected String label() { return "Nhân vật"; }
    @Override protected String basePath() { return "/admin/nhan-vat"; }
    @Override protected String titleField() { return "name"; }
    @Override protected String titleOf(Person x) { return x.getName(); }
    @Override protected List<Person> findAll() { return service.getPeople(); }
    @Override protected Optional<Person> findById(Long id) { return service.findPerson(id); }
    @Override protected Person save(Person x) { return service.save(x); }
    @Override protected void delete(Long id) { service.deletePerson(id); }

    @Override protected Person blank() { return new Person(null, null, null, null, null, 100); }

    @Override protected Row toRow(Person p) {
        return new Row(p.getId(), p.getName(), joinNonNull(p.getTitle(), p.getLifespan()), "/nhan-vat/" + p.getId());
    }

    @Override protected List<Field> fields() {
        return List.of(
                text("name", "Họ tên", true),
                text("title", "Danh hiệu / vai trò", false),
                text("lifespan", "Năm sinh – năm mất", false),
                text("hometown", "Quê quán", false),
                new Field("sortOrder", "Thứ tự hiển thị", "number", false, "Số nhỏ hiện trước"),
                new Field("biography", "Tiểu sử", "textarea", false, null),
                new Field("imageUrl", "Ảnh (đường dẫn)", "url", false,
                        "Link ảnh https://... hoặc đường dẫn trong web, ví dụ /img/anh/ten-anh.jpg"),
                new Field("imageCredit", "Ghi công ảnh", "text", false,
                        "Tác giả và giấy phép, ví dụ: Ảnh: Nguyễn Văn A – CC BY-SA 4.0"));
    }
}
