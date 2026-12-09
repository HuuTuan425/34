package com.haiduong.controller;

import com.haiduong.config.DistrictLocations;
import com.haiduong.model.District;
import com.haiduong.model.SchoolLevel;
import com.haiduong.service.DistrictService;
import com.haiduong.service.SchoolService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class DistrictController {

    private final DistrictService districtService;
    private final SchoolService schoolService;

    public DistrictController(DistrictService districtService, SchoolService schoolService) {
        this.districtService = districtService;
        this.schoolService = schoolService;
    }

    @GetMapping("/huyen")
    public String list(Model model) {
        model.addAttribute("active", "huyen");
        model.addAttribute("districts", districtService.findAll());
        model.addAttribute("communeSummary", districtService.getCommuneSummary());
        model.addAttribute("communeTotal", districtService.countCommunes());
        return "districts";
    }

    @GetMapping("/huyen/{slug}")
    public String detail(@PathVariable String slug, Model model) {
        District district = districtService.findBySlug(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("active", "huyen");
        model.addAttribute("district", district);
        model.addAttribute("mapCenter", DistrictLocations.CENTERS.get(slug));
        model.addAttribute("communesByType", districtService.getCommunesByType(district));
        model.addAttribute("communeSummary", districtService.getCommuneSummary().get(slug));
        model.addAttribute("thpt", schoolService.findByDistrictAndLevel(district, SchoolLevel.THPT));
        model.addAttribute("thcs", schoolService.findByDistrictAndLevel(district, SchoolLevel.THCS));
        model.addAttribute("tieuHoc", schoolService.findByDistrictAndLevel(district, SchoolLevel.TIEU_HOC));
        return "district-detail";
    }
}
