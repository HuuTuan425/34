package com.haiduong.service;

import com.haiduong.model.Festival;
import com.haiduong.repository.FestivalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Lễ hội: xem theo tháng âm lịch và quản trị. */
@Service
public class FestivalService {

    static final String[] MONTHS = {"", "Tháng Giêng", "Tháng Hai", "Tháng Ba", "Tháng Tư", "Tháng Năm", "Tháng Sáu",
            "Tháng Bảy", "Tháng Tám", "Tháng Chín", "Tháng Mười", "Tháng Mười một", "Tháng Chạp"};

    private final FestivalRepository repository;

    public FestivalService(FestivalRepository repository) {
        this.repository = repository;
    }

    public List<Festival> getFestivals() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing((Festival f) -> f.getLunarMonth() == null ? 99 : f.getLunarMonth())
                        .thenComparing(Festival::getId))
                .toList();
    }

    /** Nhóm theo tháng âm lịch: "Tháng Giêng" → [...]; lễ hội chưa rõ tháng xếp cuối. */
    public Map<String, List<Festival>> byMonth() {
        return byMonth(getFestivals());
    }

    public Map<String, List<Festival>> byMonth(List<Festival> festivals) {
        Map<String, List<Festival>> map = new LinkedHashMap<>();
        for (Festival f : festivals) {
            Integer m = f.getLunarMonth();
            String key = m != null && m >= 1 && m <= 12 ? MONTHS[m] + " (âm lịch)" : "Thời gian khác";
            map.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(f);
        }
        return map;
    }

    /** Ô lịch của một tháng âm lịch: số lễ hội và id mục để nhảy tới. */
    public record MonthCell(int month, String label, String anchor, int count) {}

    public List<MonthCell> monthCells(List<Festival> festivals) {
        List<MonthCell> cells = new java.util.ArrayList<>();
        for (int m = 1; m <= 12; m++) {
            final int month = m;
            int count = (int) festivals.stream().filter(f -> f.getLunarMonth() != null && f.getLunarMonth() == month).count();
            cells.add(new MonthCell(m, MONTHS[m].replace("Tháng ", ""), "thang-" + m, count));
        }
        return cells;
    }

    /** id mục (anchor) cho nhóm tháng trong byMonth. */
    public static String anchorOf(String monthKey) {
        for (int m = 1; m <= 12; m++) {
            if (monthKey.equals(MONTHS[m] + " (âm lịch)")) {
                return "thang-" + m;
            }
        }
        return "thang-khac";
    }

    /**
     * Xác định huyện của lễ hội theo tên huyện trong địa điểm (VD "..., huyện Ninh Giang").
     * Trả về null nếu không nhận ra.
     */
    public static com.haiduong.model.District districtOf(Festival f, List<com.haiduong.model.District> districts) {
        String loc = f.getLocation() == null ? "" : f.getLocation();
        for (com.haiduong.model.District d : districts) {
            if ("tp-hai-duong".equals(d.getSlug())) {
                if (loc.contains("TP Hải Dương") || loc.contains("thành phố Hải Dương")) {
                    return d;
                }
            } else if (loc.contains(d.getName())) {
                return d;
            }
        }
        return null;
    }

    public Optional<Festival> find(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Festival save(Festival f) {
        return repository.save(f);
    }

    @Transactional
    public void delete(Long id) {
        repository.deleteById(id);
    }

    public long count() {
        return repository.count();
    }
}
