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

    private final com.haiduong.repository.DistrictRepository districtRepository;

    public CultureController(CultureService cultureService, FestivalService festivalService,
                             com.haiduong.repository.DistrictRepository districtRepository) {
        this.cultureService = cultureService;
        this.festivalService = festivalService;
        this.districtRepository = districtRepository;
    }

    /** Ô lọc huyện trên trang lễ hội. */
    public record DistrictChip(String slug, String name, long count) {}

    @GetMapping("/le-hoi")
    public String festivals(@org.springframework.web.bind.annotation.RequestParam(name = "huyen", required = false) String huyen,
                            Model model) {
        model.addAttribute("active", "du-lich");
        java.util.List<com.haiduong.model.District> districts = districtRepository.findAllByOrderBySortOrderAsc();
        java.util.List<com.haiduong.model.Festival> all = festivalService.getFestivals();
        java.util.Map<Long, com.haiduong.model.District> districtById = new java.util.HashMap<>();
        all.forEach(f -> {
            com.haiduong.model.District d = FestivalService.districtOf(f, districts);
            if (d != null) {
                districtById.put(f.getId(), d);
            }
        });
        java.util.List<DistrictChip> chips = districts.stream()
                .map(d -> new DistrictChip(d.getSlug(), d.getFullName(),
                        districtById.values().stream().filter(x -> x.getSlug().equals(d.getSlug())).count()))
                .filter(c -> c.count() > 0)
                .toList();
        String selected = chips.stream().anyMatch(c -> c.slug().equals(huyen)) ? huyen : null;
        java.util.List<com.haiduong.model.Festival> shown = selected == null ? all : all.stream()
                .filter(f -> districtById.containsKey(f.getId()) && selected.equals(districtById.get(f.getId()).getSlug()))
                .toList();
        model.addAttribute("festivalsByMonth", festivalService.byMonth(shown));
        model.addAttribute("monthCells", festivalService.monthCells(shown));
        model.addAttribute("districtChips", chips);
        model.addAttribute("districtById", districtById);
        model.addAttribute("huyen", selected);
        model.addAttribute("totalFestivals", all.size());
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

    /** Nhóm loại hình cho bộ lọc trang Du lịch: slug → (tên, các loại trong dữ liệu). */
    public record SiteGroup(String slug, String label, java.util.Set<String> categories) {
    }

    static final java.util.List<SiteGroup> SITE_GROUPS = java.util.List.of(
            new SiteGroup("di-tich", "Di tích lịch sử", java.util.Set.of("Di tích quốc gia đặc biệt", "Di tích lịch sử")),
            new SiteGroup("tam-linh", "Đền, chùa", java.util.Set.of("Tâm linh")),
            new SiteGroup("lang-nghe", "Làng nghề, làng cổ", java.util.Set.of("Làng nghề", "Làng cổ")),
            new SiteGroup("thien-nhien", "Danh thắng, sinh thái", java.util.Set.of("Danh thắng", "Sinh thái", "Đô thị")));

    @GetMapping("/du-lich")
    public String tourism(@org.springframework.web.bind.annotation.RequestParam(required = false) String loai, Model model) {
        model.addAttribute("active", "du-lich");
        var group = SITE_GROUPS.stream().filter(g -> g.slug().equals(loai)).findFirst().orElse(null);
        var all = cultureService.getTouristSites();
        java.util.Map<String, Long> groupCounts = new java.util.HashMap<>();
        for (SiteGroup g : SITE_GROUPS) {
            groupCounts.put(g.slug(), all.stream().filter(x -> g.categories().contains(x.getCategory())).count());
        }
        model.addAttribute("groupCounts", groupCounts);
        model.addAttribute("totalSites", all.size());
        var sites = all.stream()
                .filter(x -> group == null || group.categories().contains(x.getCategory()))
                .toList();
        model.addAttribute("groups", SITE_GROUPS);
        model.addAttribute("loai", group == null ? null : group.slug());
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
