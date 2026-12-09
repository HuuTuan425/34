package com.haiduong.controller;

import com.haiduong.service.CultureService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Đặc sản, du lịch, nhân vật tiêu biểu. */
@Controller
public class CultureController {

    private final CultureService cultureService;

    public CultureController(CultureService cultureService) {
        this.cultureService = cultureService;
    }

    @GetMapping("/dac-san")
    public String specialties(Model model) {
        model.addAttribute("active", "dac-san");
        model.addAttribute("specialties", cultureService.getSpecialties());
        return "specialties";
    }

    @GetMapping("/du-lich")
    public String tourism(Model model) {
        model.addAttribute("active", "du-lich");
        model.addAttribute("sites", cultureService.getTouristSites());
        return "tourism";
    }

    @GetMapping("/nhan-vat")
    public String people(Model model) {
        model.addAttribute("active", "nhan-vat");
        model.addAttribute("people", cultureService.getPeople());
        return "people";
    }
}
