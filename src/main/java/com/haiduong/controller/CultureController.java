package com.haiduong.controller;

import com.haiduong.service.CultureService;
import com.haiduong.service.FestivalService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/** Đặc sản, du lịch, nhân vật tiêu biểu. */
@Controller
public class CultureController {

    private final CultureService cultureService;
    private final FestivalService festivalService;

    public CultureController(CultureService cultureService, FestivalService festivalService) {
        this.cultureService = cultureService;
        this.festivalService = festivalService;
    }

    @GetMapping("/le-hoi")
    public String festivals(Model model) {
        model.addAttribute("active", "du-lich");
        model.addAttribute("festivalsByMonth", festivalService.byMonth());
        model.addAttribute("pageDescription",
                "Lịch lễ hội truyền thống Hải Dương trong năm: Côn Sơn – Kiếp Bạc mùa xuân, mùa thu, đền Cao, đền Tranh, Văn Miếu Mao Điền.");
        return "festivals";
    }

    /** Thư viện ảnh: gom ảnh của di tích, đặc sản, nhân vật. */
    @GetMapping("/thu-vien-anh")
    public String gallery(Model model) {
        java.util.List<Photo> photos = new java.util.ArrayList<>();
        cultureService.getTouristSites().stream().filter(x -> x.getImageUrl() != null).forEach(x ->
                photos.add(new Photo(x.getImageUrl(), x.getName(), x.getImageCredit(), "/du-lich/" + x.getId(), "Du lịch")));
        cultureService.getSpecialties().stream().filter(x -> x.getImageUrl() != null).forEach(x ->
                photos.add(new Photo(x.getImageUrl(), x.getName(), x.getImageCredit(), "/dac-san/" + x.getId(), "Đặc sản")));
        cultureService.getPeople().stream().filter(x -> x.getImageUrl() != null).forEach(x ->
                photos.add(new Photo(x.getImageUrl(), x.getName(), x.getImageCredit(), "/nhan-vat/" + x.getId(), "Nhân vật")));
        model.addAttribute("photos", photos);
        model.addAttribute("pageDescription", "Thư viện ảnh di tích, đặc sản và nhân vật tiêu biểu của Hải Dương.");
        return "gallery";
    }

    /** Một ảnh trong thư viện. */
    public record Photo(String url, String title, String credit, String link, String category) {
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
        var sites = cultureService.getTouristSites();
        model.addAttribute("sites", sites);
        model.addAttribute("mapSites", sites.stream().filter(x -> x.getLat() != null && x.getLng() != null).toList());
        return "tourism";
    }

    @GetMapping("/dac-san/{id}")
    public String specialty(@PathVariable Long id, Model model) {
        var item = cultureService.findSpecialty(id).orElseThrow(CultureController::notFound);
        model.addAttribute("active", "dac-san");
        model.addAttribute("item", item);
        model.addAttribute("pageDescription", item.getDescription());
        model.addAttribute("pageImage", item.getImageUrl());
        model.addAttribute("others", cultureService.getSpecialties().stream()
                .filter(x -> !x.getId().equals(id)).limit(4).toList());
        return "specialty-detail";
    }

    @GetMapping("/du-lich/{id}")
    public String site(@PathVariable Long id, Model model) {
        var item = cultureService.findSite(id).orElseThrow(CultureController::notFound);
        model.addAttribute("active", "du-lich");
        model.addAttribute("item", item);
        model.addAttribute("pageDescription", item.getDescription());
        model.addAttribute("pageImage", item.getImageUrl());
        model.addAttribute("others", cultureService.getTouristSites().stream()
                .filter(x -> !x.getId().equals(id)).limit(3).toList());
        return "site-detail";
    }

    @GetMapping("/nhan-vat/{id}")
    public String person(@PathVariable Long id, Model model) {
        var item = cultureService.findPerson(id).orElseThrow(CultureController::notFound);
        model.addAttribute("active", "nhan-vat");
        model.addAttribute("item", item);
        model.addAttribute("pageDescription", item.getBiography());
        model.addAttribute("pageImage", item.getImageUrl());
        model.addAttribute("others", cultureService.getPeople().stream()
                .filter(x -> !x.getId().equals(id)).limit(4).toList());
        return "person-detail";
    }

    private static ResponseStatusException notFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }

    @GetMapping("/nhan-vat")
    public String people(Model model) {
        model.addAttribute("active", "nhan-vat");
        model.addAttribute("people", cultureService.getPeople());
        return "people";
    }
}
