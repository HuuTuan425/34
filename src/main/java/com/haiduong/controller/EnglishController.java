package com.haiduong.controller;

import com.haiduong.model.Specialty;
import com.haiduong.model.TouristSite;
import com.haiduong.service.CultureService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Trang giới thiệu bằng tiếng Anh cho khách du lịch nước ngoài. */
@Controller
public class EnglishController {

    /** Tên + mô tả tiếng Anh, khoá theo tên tiếng Việt trong CSDL. */
    record En(String name, String area, String text) {
    }

    /** Một mục hiển thị: nội dung tiếng Anh + ảnh, đường dẫn lấy từ CSDL. */
    public record Item(String name, String vietnameseName, String area, String text, String imageUrl,
                       String imageCredit, String url) {
    }

    /** Điểm trên bản đồ. */
    public record MapPoint(String name, double lat, double lng, String area) {
    }

    static final Map<String, En> SITES = new LinkedHashMap<>();
    static final Map<String, En> FOODS = new LinkedHashMap<>();

    static {
        SITES.put("Khu di tích Côn Sơn – Kiếp Bạc", new En("Côn Sơn – Kiếp Bạc Relic Complex", "Chí Linh",
                "A special national relic site. Côn Sơn Pagoda is linked with the Trúc Lâm Zen school and with Nguyễn Trãi, "
                        + "the 15th-century scholar and strategist who retired here. Kiếp Bạc Temple honours Trần Hưng Đạo, "
                        + "the general who defeated the Mongol–Yuan invasions in the 13th century."));
        SITES.put("Đền thờ Chu Văn An (núi Phượng Hoàng)", new En("Chu Văn An Temple, Phượng Hoàng Mountain", "Chí Linh",
                "Honours Chu Văn An (1292–1370), the most revered teacher of the Trần dynasty, who spent his last years "
                        + "teaching on this mountain. A forest path leads up to the temple."));
        SITES.put("Văn Miếu Mao Điền", new En("Mao Điền Temple of Literature", "Cẩm Giàng",
                "One of the largest Confucian Temples of Literature in northern Vietnam and the former examination ground "
                        + "of the old Hải Dương region. Students still come to pray before their exams."));
        SITES.put("Động Kính Chủ", new En("Kính Chủ Cave", "Kinh Môn",
                "A limestone cave on Dương Nham mountain whose walls carry centuries-old poems and inscriptions."));
        SITES.put("Đền Cao An Phụ", new En("Cao Temple on An Phụ Mountain", "Kinh Môn",
                "Dedicated to Prince Trần Liễu, father of Trần Hưng Đạo, with wide views over the Kinh Môn plains."));
        SITES.put("Chùa Thanh Mai", new En("Thanh Mai Pagoda", "Chí Linh",
                "A mountain pagoda of the Trúc Lâm Zen school, associated with Pháp Loa, the school's second patriarch."));
        SITES.put("Đền Bia – Tuệ Tĩnh", new En("Bia Temple (Tuệ Tĩnh)", "Cẩm Giàng",
                "Honours Tuệ Tĩnh, the 14th-century monk-physician regarded as the father of Vietnamese traditional medicine."));
        SITES.put("Đảo Cò Chi Lăng Nam", new En("Chi Lăng Nam Stork Island", "Thanh Miện",
                "A small island in a lake that is home to thousands of storks and herons – best visited at dusk."));
        SITES.put("Làng gốm Chu Đậu", new En("Chu Đậu Pottery Village", "Nam Sách",
                "Home of the blue-and-white ceramics of the 14th–17th centuries, revived after pieces were found in old shipwrecks."));
        SITES.put("Làng cổ Mộ Trạch", new En("Mộ Trạch Ancient Village", "Bình Giang",
                "Known as the 'village of doctors' for its many imperial-exam laureates; birthplace of the mathematician Vũ Hữu."));
        SITES.put("Làng nghề chạm khắc gỗ Đông Giao", new En("Đông Giao Wood-Carving Village", "Cẩm Giàng",
                "A craft village making carved wooden furniture, statues and temple ornaments."));
        SITES.put("Hồ Bạch Đằng", new En("Bạch Đằng Lake", "Hải Dương city",
                "A lake in the city centre – a pleasant place for an evening walk."));

        FOODS.put("Bánh đậu xanh", new En("Mung bean cake", "Hải Dương city",
                "The best-known souvenir of Hải Dương: soft, sweet cakes of mung bean, sugar and a little fat."));
        FOODS.put("Vải thiều Thanh Hà", new En("Thanh Hà lychees", "Thanh Hà",
                "Sweet, small-seeded lychees, in season around late May and June."));
        FOODS.put("Bánh gai Ninh Giang", new En("Ninh Giang black rice cake", "Ninh Giang",
                "Glutinous rice cake coloured black with ramie leaves and filled with mung bean, coconut and lard."));
        FOODS.put("Rươi và chả rươi Tứ Kỳ", new En("Ragworm omelette (chả rươi)", "Tứ Kỳ",
                "A seasonal delicacy made with paddy ragworms, available in the ninth and tenth lunar months."));
        FOODS.put("Rượu Phú Lộc", new En("Phú Lộc rice wine", "Cẩm Giàng", "A traditional wine distilled from glutinous rice."));
        FOODS.put("Hành tỏi Kinh Môn", new En("Kinh Môn shallots and garlic", "Kinh Môn", "Small, fragrant shallots and garlic."));
        FOODS.put("Cà rốt Cẩm Giàng", new En("Cẩm Giàng carrots", "Cẩm Giàng", "Carrots grown on the river plains, harvested in winter."));
        FOODS.put("Gà đồi Chí Linh", new En("Chí Linh hill chicken", "Chí Linh", "Free-range chicken raised on the hills of Chí Linh."));
    }

    private final CultureService cultureService;
    private final com.haiduong.repository.DistrictRepository districtRepository;

    public EnglishController(CultureService cultureService, com.haiduong.repository.DistrictRepository districtRepository) {
        this.cultureService = cultureService;
        this.districtRepository = districtRepository;
    }

    @GetMapping("/en")
    public String english(Model model) {
        Map<String, TouristSite> sites = cultureService.getTouristSites().stream()
                .collect(Collectors.toMap(TouristSite::getName, Function.identity(), (a, b) -> a));
        Map<String, Specialty> foods = cultureService.getSpecialties().stream()
                .collect(Collectors.toMap(Specialty::getName, Function.identity(), (a, b) -> a));
        List<Item> siteItems = new ArrayList<>();
        SITES.forEach((vi, en) -> {
            TouristSite s = sites.get(vi);
            if (s != null) {
                siteItems.add(new Item(en.name(), vi, en.area(), en.text(), s.getImageUrl(), s.getImageCredit(), "/du-lich/" + s.getId()));
            }
        });
        List<Item> foodItems = new ArrayList<>();
        FOODS.forEach((vi, en) -> {
            Specialty s = foods.get(vi);
            if (s != null) {
                foodItems.add(new Item(en.name(), vi, en.area(), en.text(), s.getImageUrl(), s.getImageCredit(), "/dac-san/" + s.getId()));
            }
        });
        model.addAttribute("lang", "en");
        model.addAttribute("sites", siteItems);
        model.addAttribute("foods", foodItems);
        model.addAttribute("mapSites", cultureService.getTouristSites().stream()
                .filter(x -> x.getLat() != null && x.getLng() != null)
                .map(x -> new MapPoint(SITES.containsKey(x.getName()) ? SITES.get(x.getName()).name() : x.getName(),
                        x.getLat(), x.getLng(), SITES.containsKey(x.getName()) ? SITES.get(x.getName()).area() : ""))
                .toList());
        model.addAttribute("pageDescription",
                "Visit Hải Dương, Vietnam: Côn Sơn – Kiếp Bạc, temples, craft villages, festivals and local food. A travel guide in English.");
        return "en";
    }

    /** Huyện kèm số liệu từ CSDL (trung tâm, ảnh chia sẻ). */
    public record DistrictCard(EnglishContent.DistrictEn en, String viName) {}

    /** Nhân vật kèm ảnh từ CSDL. */
    public record PersonCard(EnglishContent.PersonEn en, String imageUrl, String imageCredit, String viUrl) {}

    @GetMapping("/en/districts")
    public String districts(Model model) {
        Map<String, com.haiduong.model.District> bySlug = districtRepository.findAll().stream()
                .collect(Collectors.toMap(com.haiduong.model.District::getSlug, Function.identity()));
        model.addAttribute("lang", "en");
        model.addAttribute("viUrl", "/huyen");
        model.addAttribute("districts", EnglishContent.DISTRICTS.stream()
                .map(d -> new DistrictCard(d, bySlug.containsKey(d.slug()) ? bySlug.get(d.slug()).getFullName() : ""))
                .toList());
        model.addAttribute("pageDescription",
                "The 12 cities, town and districts of former Hải Dương province: history, culture, festivals and craft villages.");
        return "en-districts";
    }

    @GetMapping("/en/districts/{slug}")
    public String district(@org.springframework.web.bind.annotation.PathVariable String slug, Model model) {
        EnglishContent.DistrictEn d = EnglishContent.district(slug)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND));
        model.addAttribute("lang", "en");
        model.addAttribute("viUrl", "/huyen/" + slug);
        model.addAttribute("d", d);
        model.addAttribute("others", EnglishContent.DISTRICTS.stream().filter(x -> !x.slug().equals(slug)).toList());
        model.addAttribute("pageDescription", d.summary());
        return "en-district";
    }

    @GetMapping("/en/people")
    public String people(Model model) {
        Map<String, com.haiduong.model.Person> byName = cultureService.getPeople().stream()
                .collect(Collectors.toMap(com.haiduong.model.Person::getName, Function.identity(), (a, b) -> a));
        model.addAttribute("lang", "en");
        model.addAttribute("viUrl", "/nhan-vat");
        model.addAttribute("people", EnglishContent.PEOPLE.stream().map(p -> {
            com.haiduong.model.Person x = byName.get(p.viName());
            return new PersonCard(p, x != null ? x.getImageUrl() : null, x != null ? x.getImageCredit() : null,
                    x != null ? "/nhan-vat/" + x.getId() : "/nhan-vat");
        }).toList());
        model.addAttribute("pageDescription",
                "Notable people of Hải Dương: Trần Hưng Đạo, Chu Văn An, Nguyễn Trãi, Mạc Đĩnh Chi, Tuệ Tĩnh and more.");
        return "en-people";
    }

    @GetMapping("/en/history")
    public String history(Model model) {
        model.addAttribute("lang", "en");
        model.addAttribute("viUrl", "/lich-su");
        model.addAttribute("events", EnglishContent.HISTORY);
        model.addAttribute("pageDescription", "A short history of Hải Dương – the Eastern Land – from the Hùng kings to 2025.");
        return "en-history";
    }
}
