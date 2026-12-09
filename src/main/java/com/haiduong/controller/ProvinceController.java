package com.haiduong.controller;

import com.haiduong.config.DistrictLocations;
import com.haiduong.service.DistrictService;
import com.haiduong.service.ProvinceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/** Tổng quan, địa lý, lịch sử tỉnh. */
@Controller
public class ProvinceController {

    /** Một điểm đánh dấu huyện trên bản đồ. */
    public record MapPoint(String slug, String name, String center, double lat, double lng) {
    }

    private final ProvinceService provinceService;
    private final DistrictService districtService;

    public ProvinceController(ProvinceService provinceService, DistrictService districtService) {
        this.provinceService = provinceService;
        this.districtService = districtService;
    }

    @GetMapping("/tong-quan")
    public String overview(Model model) {
        model.addAttribute("active", "tong-quan");
        model.addAttribute("facts", provinceService.getFacts());
        model.addAttribute("districts", districtService.findAll());
        model.addAttribute("communeSummary", districtService.getCommuneSummary());
        model.addAttribute("communeTotal", districtService.countCommunes());
        return "overview";
    }

    @GetMapping("/dia-ly")
    public String geography(Model model) {
        model.addAttribute("active", "dia-ly");
        model.addAttribute("sections", provinceService.getGeography());
        model.addAttribute("mapPoints", districtService.findAll().stream()
                .filter(d -> DistrictLocations.CENTERS.containsKey(d.getSlug()))
                .map(d -> {
                    double[] c = DistrictLocations.CENTERS.get(d.getSlug());
                    return new MapPoint(d.getSlug(), d.getFullName(), d.getCenter(), c[0], c[1]);
                })
                .toList());
        return "geography";
    }

    @GetMapping("/lich-su")
    public String history(Model model) {
        model.addAttribute("active", "lich-su");
        model.addAttribute("events", provinceService.getHistory());
        return "history";
    }
}
