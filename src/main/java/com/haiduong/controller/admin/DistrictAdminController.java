package com.haiduong.controller.admin;

import com.haiduong.model.District;
import com.haiduong.repository.DistrictRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

import static com.haiduong.controller.admin.ContentAdminController.Field.text;

/** Quản trị: 12 huyện, thị xã, thành phố (chỉ sửa nội dung, không thêm / xoá). */
@Controller
@RequestMapping("/admin/huyen")
public class DistrictAdminController extends ContentAdminController<District> {

    private final DistrictRepository repository;

    public DistrictAdminController(DistrictRepository repository) {
        this.repository = repository;
    }

    @Override protected String label() { return "Huyện, thị xã, thành phố"; }
    @Override protected String basePath() { return "/admin/huyen"; }
    @Override protected String titleField() { return "name"; }
    @Override protected String titleOf(District x) { return x.getName(); }
    @Override protected List<District> findAll() { return repository.findAllByOrderBySortOrderAsc(); }
    @Override protected Optional<District> findById(Long id) { return repository.findById(id); }
    @Override protected District save(District x) { return repository.save(x); }
    @Override protected void delete(Long id) { throw new UnsupportedOperationException(); }
    @Override protected District blank() { return new District(); }
    @Override protected boolean canCreateAndDelete() { return false; }

    @Override protected Row toRow(District d) {
        return new Row(d.getId(), d.getFullName(), d.getCenter(), "/huyen/" + d.getSlug());
    }

    @Override protected List<Field> fields() {
        return List.of(
                text("name", "Tên (không kèm “Huyện”, “Thành phố”)", true),
                text("center", "Trung tâm hành chính", false),
                new Field("summary", "Giới thiệu ngắn", "textarea", false, "Hiện dưới tên huyện và trên danh sách huyện"),
                new Field("history", "Lịch sử (đoạn mở đầu)", "textarea", false, null),
                new Field("culture", "Lịch sử – văn hoá (các mục)", "textarea", false,
                        "Mỗi mục một dòng, dạng: Tiêu đề :: nội dung. Ví dụ: Lễ hội :: Lễ hội đền ... diễn ra tháng Giêng."),
                new Field("highlights", "Điểm nổi bật", "text", false, "Cách nhau bằng dấu chấm phẩy ;"));
    }
}
