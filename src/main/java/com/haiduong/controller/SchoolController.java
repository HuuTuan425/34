package com.haiduong.controller;

import com.haiduong.dto.SchoolForm;
import com.haiduong.model.SchoolLevel;
import com.haiduong.service.DistrictService;
import com.haiduong.service.SchoolService;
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
                       Model model) {
        model.addAttribute("active", "truong-hoc");
        model.addAttribute("levels", SchoolLevel.values());
        model.addAttribute("level", level);
        model.addAttribute("huyen", huyen);
        model.addAttribute("q", q);
        model.addAttribute("districts", districtService.findAll());
        model.addAttribute("schools", schoolService.search(level, huyen, q));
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
