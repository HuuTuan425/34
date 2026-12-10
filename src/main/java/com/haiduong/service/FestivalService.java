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
        Map<String, List<Festival>> map = new LinkedHashMap<>();
        for (Festival f : getFestivals()) {
            Integer m = f.getLunarMonth();
            String key = m != null && m >= 1 && m <= 12 ? MONTHS[m] + " (âm lịch)" : "Thời gian khác";
            map.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(f);
        }
        return map;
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
