package com.haiduong.controller.admin;

import com.haiduong.model.HistoryEvent;
import com.haiduong.service.CultureService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

import static com.haiduong.controller.admin.ContentAdminController.Field.text;

/** Quản trị: Mốc lịch sử. */
@Controller
@RequestMapping("/admin/lich-su")
public class HistoryAdminController extends ContentAdminController<HistoryEvent> {

    private final CultureService service;

    public HistoryAdminController(CultureService service) {
        this.service = service;
    }

    @Override protected String label() { return "Mốc lịch sử"; }
    @Override protected String basePath() { return "/admin/lich-su"; }
    @Override protected String titleField() { return "title"; }
    @Override protected String titleOf(HistoryEvent x) { return x.getTitle(); }
    @Override protected List<HistoryEvent> findAll() { return service.getHistory(); }
    @Override protected Optional<HistoryEvent> findById(Long id) { return service.findHistory(id); }
    @Override protected HistoryEvent save(HistoryEvent x) { return service.save(x); }
    @Override protected void delete(Long id) { service.deleteHistory(id); }

    @Override protected HistoryEvent blank() { return new HistoryEvent(null, null, null, 100); }

    @Override protected Row toRow(HistoryEvent h) {
        return new Row(h.getId(), h.getTitle(), h.getPeriod(), "/lich-su");
    }

    @Override protected List<Field> fields() {
        return List.of(
                text("period", "Thời kỳ / năm", false),
                text("title", "Tiêu đề", true),
                new Field("sortOrder", "Thứ tự hiển thị", "number", false, "Số nhỏ hiện trước"),
                new Field("content", "Nội dung", "textarea", false, null));
    }
}
