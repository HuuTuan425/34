package com.haiduong.service;

import com.haiduong.model.Commune;
import com.haiduong.model.District;
import com.haiduong.repository.CommuneRepository;
import com.haiduong.repository.DistrictRepository;
import com.haiduong.repository.SchoolRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Tìm kiếm chung toàn trang. Không phân biệt hoa/thường và có dấu/không dấu
 * ("hai duong" khớp "Hải Dương"). Dữ liệu ít (vài trăm dòng) nên lọc trong bộ nhớ.
 */
@Service
public class SearchService {

    /** Một nhóm kết quả (VD: "Trường học") gồm các mục có tiêu đề, mô tả ngắn, đường dẫn. */
    public record Hit(String title, String subtitle, String url) {
    }

    public record Group(String name, List<Hit> hits, int total) {
    }

    static final int MAX_PER_GROUP = 20;
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");

    private final DistrictRepository districtRepository;
    private final CommuneRepository communeRepository;
    private final SchoolRepository schoolRepository;
    private final CultureService cultureService;
    private final MergerService mergerService;
    private final FestivalService festivalService;

    public SearchService(DistrictRepository districtRepository, CommuneRepository communeRepository,
                         SchoolRepository schoolRepository, CultureService cultureService,
                         MergerService mergerService, FestivalService festivalService) {
        this.mergerService = mergerService;
        this.festivalService = festivalService;
        this.districtRepository = districtRepository;
        this.communeRepository = communeRepository;
        this.schoolRepository = schoolRepository;
        this.cultureService = cultureService;
    }

    /** Bỏ dấu tiếng Việt, đổi đ → d, chữ thường. */
    public static String normalize(String s) {
        if (s == null) {
            return "";
        }
        String n = Normalizer.normalize(s, Normalizer.Form.NFD);
        n = MARKS.matcher(n).replaceAll("").replace('đ', 'd').replace('Đ', 'D');
        return n.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    @Transactional(readOnly = true)
    public List<Group> search(String query) {
        String q = normalize(query);
        List<Group> groups = new ArrayList<>();
        if (q.length() < 2) {
            return groups;
        }
        add(groups, "Huyện, thị xã, thành phố", districtRepository.findAllByOrderBySortOrderAsc(), q,
                d -> d.getFullName() + " " + d.getCenter(),
                d -> new Hit(d.getFullName(), d.getSummary(), "/huyen/" + d.getSlug()));
        add(groups, "Xã, phường, thị trấn",
                communeRepository.findAll(Sort.by("district.sortOrder", "sortOrder")), q,
                Commune::getFullName,
                c -> new Hit(c.getFullName(), districtName(c.getDistrict()), "/xa/" + c.getCode()));
        add(groups, "Xã, phường mới (từ 01/7/2025)", mergerService.getUnits(), q,
                MergerService.NewUnit::getFullName,
                u -> new Hit(u.getFullName(), "Thành phố Hải Phòng", "/sap-nhap#dv-" + u.code()));
        add(groups, "Lễ hội", festivalService.getFestivals(), q,
                f -> f.getName() + " " + f.getLocation(),
                f -> new Hit(f.getName(), f.getTimeLabel(), "/le-hoi#le-hoi-" + f.getId()));
        add(groups, "Đặc sản", cultureService.getSpecialties(), q,
                s -> s.getName() + " " + s.getOrigin(),
                s -> new Hit(s.getName(), s.getOrigin(), "/dac-san/" + s.getId()));
        add(groups, "Du lịch, di tích", cultureService.getTouristSites(), q,
                s -> s.getName() + " " + s.getLocation() + " " + s.getCategory(),
                s -> new Hit(s.getName(), s.getLocation(), "/du-lich/" + s.getId()));
        add(groups, "Nhân vật", cultureService.getPeople(), q,
                p -> p.getName() + " " + p.getTitle() + " " + p.getHometown(),
                p -> new Hit(p.getName(), p.getTitle(), "/nhan-vat/" + p.getId()));
        add(groups, "Lịch sử", cultureService.getHistory(), q,
                h -> h.getTitle() + " " + h.getPeriod() + " " + h.getContent(),
                h -> new Hit(h.getTitle(), h.getPeriod(), "/lich-su"));
        add(groups, "Trường học", schoolRepository.findAll(Sort.by("level", "name")).stream()
                        .filter(s -> !s.isHidden()).toList(), q,
                s -> s.getName(),
                s -> new Hit(s.getName(), s.getLevel().getLabel() + " · " + s.getDistrict().getFullName(),
                        "/truong-hoc?level=" + s.getLevel() + "&huyen=" + s.getDistrict().getSlug()
                                + "&q=" + java.net.URLEncoder.encode(s.getName(), java.nio.charset.StandardCharsets.UTF_8)));
        return groups;
    }

    private static String districtName(District d) {
        return d == null ? "" : d.getFullName();
    }

    private static <T> void add(List<Group> groups, String name, List<T> items, String q,
                                Function<T, String> text, Function<T, Hit> toHit) {
        List<Hit> hits = new ArrayList<>();
        int total = 0;
        for (T item : items) {
            if (normalize(text.apply(item)).contains(q)) {
                total++;
                if (hits.size() < MAX_PER_GROUP) {
                    hits.add(toHit.apply(item));
                }
            }
        }
        if (total > 0) {
            groups.add(new Group(name, hits, total));
        }
    }
}
