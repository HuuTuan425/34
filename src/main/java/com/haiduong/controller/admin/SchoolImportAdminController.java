package com.haiduong.controller.admin;

import com.haiduong.model.SchoolLevel;
import com.haiduong.service.SchoolImportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Quản trị: nhập danh sách trường hàng loạt (VD: danh sách trường tiểu học từ Phòng GD&ĐT). */
@Controller
@RequestMapping("/admin/truong-hoc/nhap")
public class SchoolImportAdminController {

    private final SchoolImportService importService;

    public SchoolImportAdminController(SchoolImportService importService) {
        this.importService = importService;
    }

    @GetMapping
    public String form(Model model) {
        model.addAttribute("levels", SchoolLevel.values());
        model.addAttribute("level", SchoolLevel.TIEU_HOC);
        return "admin/school-import";
    }

    @PostMapping
    public String submit(@RequestParam SchoolLevel level, @RequestParam(defaultValue = "") String data, Model model) {
        model.addAttribute("levels", SchoolLevel.values());
        model.addAttribute("level", level);
        model.addAttribute("result", importService.importText(level, data));
        return "admin/school-import";
    }
}
