package com.haiduong.service;

import com.haiduong.model.Commune;
import com.haiduong.model.District;
import com.haiduong.repository.CommuneRepository;
import com.haiduong.repository.DistrictRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DistrictService {

    /** Thứ tự hiển thị các loại đơn vị cấp xã. */
    private static final List<String> COMMUNE_TYPES = List.of("Phường", "Thị trấn", "Xã");

    private final DistrictRepository districtRepository;
    private final CommuneRepository communeRepository;

    public DistrictService(DistrictRepository districtRepository, CommuneRepository communeRepository) {
        this.districtRepository = districtRepository;
        this.communeRepository = communeRepository;
    }

    public List<District> findAll() {
        return districtRepository.findAllByOrderBySortOrderAsc();
    }

    public Optional<District> findBySlug(String slug) {
        return districtRepository.findBySlug(slug);
    }

    public Optional<District> findById(Long id) {
        return districtRepository.findById(id);
    }

    /** Các xã/phường/thị trấn của một huyện, nhóm theo loại (Phường → Thị trấn → Xã). */
    public Map<String, List<Commune>> getCommunesByType(District district) {
        Map<String, List<Commune>> grouped = communeRepository.findByDistrictOrderBySortOrderAsc(district)
                .stream().collect(Collectors.groupingBy(Commune::getType));
        Map<String, List<Commune>> ordered = new LinkedHashMap<>();
        COMMUNE_TYPES.forEach(t -> {
            if (grouped.containsKey(t)) {
                ordered.put(t, grouped.get(t));
            }
        });
        return ordered;
    }

    /** Tóm tắt số đơn vị cấp xã của từng huyện, ví dụ "3 phường, 1 thị trấn, 12 xã". Khoá: slug huyện. */
    public Map<String, String> getCommuneSummary() {
        Map<String, Map<String, Long>> counts = new HashMap<>();
        for (Object[] r : communeRepository.countByDistrictAndType()) {
            counts.computeIfAbsent((String) r[0], k -> new HashMap<>()).put((String) r[1], (Long) r[2]);
        }
        Map<String, String> summary = new HashMap<>();
        counts.forEach((slug, byType) -> summary.put(slug, COMMUNE_TYPES.stream()
                .filter(byType::containsKey)
                .map(t -> byType.get(t) + " " + t.toLowerCase())
                .collect(Collectors.joining(", "))));
        return summary;
    }

    public long countCommunes() {
        return communeRepository.count();
    }
}
