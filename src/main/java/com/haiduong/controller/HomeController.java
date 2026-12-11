package com.haiduong.controller;

import com.haiduong.config.DistrictLocations;
import com.haiduong.model.SchoolLevel;
import com.haiduong.service.CultureService;
import com.haiduong.service.DistrictService;
import com.haiduong.service.ProvinceService;
import com.haiduong.service.SchoolService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ProvinceService provinceService;
    private final DistrictService districtService;
    private final CultureService cultureService;
    private final SchoolService schoolService;

    public HomeController(ProvinceService provinceService, DistrictService districtService,
                          CultureService cultureService, SchoolService schoolService) {
        this.provinceService = provinceService;
        this.districtService = districtService;
        this.cultureService = cultureService;
        this.schoolService = schoolService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("active", "home");
        model.addAttribute("facts", provinceService.getFacts());
        model.addAttribute("districts", districtService.findAll());
        model.addAttribute("specialties", cultureService.getSpecialties().stream().limit(4).toList());
        model.addAttribute("sites", cultureService.getTouristSites().stream().limit(4).toList());
        model.addAttribute("crafts", cultureService.getTouristSites().stream()
                .filter(x -> "Làng nghề".equals(x.getCategory()) || "Làng cổ".equals(x.getCategory()))
                .toList());
        model.addAttribute("mapPoints", districtService.findAll().stream()
                .filter(d -> DistrictLocations.CENTERS.containsKey(d.getSlug()))
                .map(d -> {
                    double[] c = DistrictLocations.CENTERS.get(d.getSlug());
                    return new ProvinceController.MapPoint(d.getSlug(), d.getFullName(), d.getCenter(), c[0], c[1]);
                })
                .toList());
        model.addAttribute("thptCount", schoolService.countByLevel(SchoolLevel.THPT));
        model.addAttribute("thcsCount", schoolService.countByLevel(SchoolLevel.THCS));
        return "index";
    }
}
