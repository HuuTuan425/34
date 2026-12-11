package com.haiduong.controller;

import com.haiduong.dto.SchoolForm;
import com.haiduong.model.SchoolLevel;
import com.haiduong.service.DistrictService;
import com.haiduong.service.SchoolService;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/truong-hoc")
public class SchoolController {

    private final SchoolService schoolService;
    private final DistrictService districtService;

    public SchoolController(SchoolService schoolService, DistrictService districtService) {
        this.schoolService = schoolService;
        this.districtService = districtService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "THPT") SchoolLevel level,
                       @RequestParam(required = false) String huyen,
                       @RequestParam(required = false) String q,
                       @RequestParam(defaultValue = "1") int page,
                       Model model) {
        model.addAttribute("active", "truong-hoc");
        model.addAttribute("levels", SchoolLevel.values());
        java.util.Map<SchoolLevel, Long> levelCounts = new java.util.EnumMap<>(SchoolLevel.class);
        for (SchoolLevel l : SchoolLevel.values()) levelCounts.put(l, schoolService.countByLevel(l));
        model.addAttribute("levelCounts", levelCounts);
        model.addAttribute("level", level);
        model.addAttribute("huyen", huyen);
        model.addAttribute("q", q);
        model.addAttribute("districts", districtService.findAll());
        var result = schoolService.search(level, huyen, q, page - 1);
        model.addAttribute("schools", result.getContent());
        model.addAttribute("pageData", result);
        model.addAttribute("page", result.getNumber() + 1);
        model.addAttribute("firstIndex", result.getNumber() * SchoolService.PAGE_SIZE);
        return "schools";
    }

    @GetMapping("/them")
    public String createForm(@RequestParam(required = false) SchoolLevel level, Model model) {
        SchoolForm form = new SchoolForm();
        form.setLevel(level);
        model.addAttribute("schoolForm", form);
        return prepareForm(model);
    }

    @PostMapping("/them")
    public String create(@Valid @ModelAttribute("schoolForm") SchoolForm form,
                         BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return prepareForm(model);
        }
        var school = schoolService.create(form);
        redirect.addFlashAttribute("message", "Đã thêm: " + school.getName());
        return "redirect:/truong-hoc?level=" + school.getLevel()
                + "&huyen=" + school.getDistrict().getSlug();
    }

    @GetMapping("/{id}/sua")
    public String editForm(@PathVariable Long id, Model model) {
        var school = schoolService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("schoolForm", SchoolForm.from(school));
        model.addAttribute("schoolId", id);
        return prepareForm(model);
    }

    @PostMapping("/{id}/sua")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("schoolForm") SchoolForm form,
                       BindingResult result, Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("schoolId", id);
            return prepareForm(model);
        }
        var school = schoolService.update(id, form);
        redirect.addFlashAttribute("message", "Đã cập nhật: " + school.getName());
        return "redirect:/truong-hoc?level=" + school.getLevel()
                + "&huyen=" + school.getDistrict().getSlug();
    }

    @PostMapping("/{id}/xoa")
    public String delete(@PathVariable Long id,
                         @RequestParam(defaultValue = "THPT") SchoolLevel level,
                         RedirectAttributes redirect) {
        schoolService.delete(id);
        redirect.addFlashAttribute("message", "Đã xoá trường học.");
        return "redirect:/truong-hoc?level=" + level;
    }

    private String prepareForm(Model model) {
        model.addAttribute("active", "truong-hoc");
        model.addAttribute("levels", SchoolLevel.values());
        model.addAttribute("districts", districtService.findAll());
        return "school-form";
    }
}
