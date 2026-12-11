package com.haiduong.controller.admin;

import com.haiduong.model.Commune;
import com.haiduong.repository.CommuneRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Quản trị: thông tin 207 xã, phường, thị trấn (chỉ sửa, không thêm / xoá). */
@Controller
@RequestMapping("/admin/xa")
public class CommuneAdminController extends ContentAdminController<Commune> {

    private final CommuneRepository repository;

    public CommuneAdminController(CommuneRepository repository) {
        this.repository = repository;
    }

    @Override protected String label() { return "Xã, phường, thị trấn"; }
    @Override protected String basePath() { return "/admin/xa"; }
    @Override protected String titleField() { return "name"; }
    @Override protected String titleOf(Commune x) { return x.getName(); }
    @Override protected Optional<Commune> findById(Long id) { return repository.findById(id); }
    @Override protected Commune save(Commune x) { return repository.save(x); }
    @Override protected void delete(Long id) { throw new UnsupportedOperationException(); }
    @Override protected Commune blank() { return new Commune(); }
    @Override protected boolean canCreateAndDelete() { return false; }

    @Override protected List<Commune> findAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing((Commune c) -> c.getDistrict().getSortOrder()).thenComparing(Commune::getSortOrder))
                .toList();
    }

    @Override protected Row toRow(Commune c) {
        String filled = (c.getHistory() != null ? "Lịch sử ✓ " : "") + (c.getCulture() != null ? "Văn hoá ✓ " : "")
                + (c.getEconomy() != null ? "Kinh tế ✓" : "");
        return new Row(c.getId(), c.getFullName(), joinNonNull(c.getDistrict().getFullName(), filled.strip()), "/xa/" + c.getCode());
    }

    @Override protected List<Field> fields() {
        return List.of(
                new Field("areaKm2", "Diện tích (km²)", "decimal", false, "Trước sáp nhập 2025"),
                new Field("population", "Dân số (người)", "number", false, null),
                new Field("populationYear", "Năm của số liệu dân số", "number", false, "Ví dụ 2019"),
                new Field("lat", "Vĩ độ", "decimal", false, "Vị trí ghim trên bản đồ, ví dụ 20.9381"),
                new Field("lng", "Kinh độ", "decimal", false, "Ví dụ 106.3307"),
                new Field("history", "Lịch sử", "textarea", false, "Mỗi đoạn một dòng"),
                new Field("culture", "Văn hoá (di tích, lễ hội, làng nghề…)", "textarea", false, "Mỗi đoạn một dòng"),
                new Field("economy", "Kinh tế", "textarea", false, "Mỗi đoạn một dòng"),
                new Field("wikiTitle", "Bài Wikipedia nguồn", "text", false,
                        "Để trống nếu nội dung do bạn tự viết – khi đó trang xã không ghi nguồn Wikipedia"));
    }
}
