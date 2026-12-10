package com.haiduong.service;

import com.haiduong.model.District;
import com.haiduong.model.School;
import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.DistrictRepository;
import com.haiduong.repository.SchoolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Nhập nhiều trường cùng lúc từ văn bản CSV (dán từ Excel/Google Sheets).
 * Mỗi dòng: {@code huyện, tên trường[, loại hình[, ghi chú]]}. Dấu phẩy hoặc Tab đều được.
 */
@Service
public class SchoolImportService {

    public static final int MAX_LINES = 2000;

    public record Result(int added, int duplicates, List<String> errors) {
    }

    private final SchoolRepository schoolRepository;
    private final DistrictRepository districtRepository;

    public SchoolImportService(SchoolRepository schoolRepository, DistrictRepository districtRepository) {
        this.schoolRepository = schoolRepository;
        this.districtRepository = districtRepository;
    }

    @Transactional
    public Result importText(SchoolLevel level, String text) {
        Map<String, District> districts = districtIndex();
        Set<String> seen = new HashSet<>();
        List<String> errors = new ArrayList<>();
        int added = 0;
        int duplicates = 0;
        String[] lines = text == null ? new String[0] : text.split("\\R");
        if (lines.length > MAX_LINES) {
            errors.add("Tối đa " + MAX_LINES + " dòng mỗi lần; chỉ xử lý " + MAX_LINES + " dòng đầu.");
        }
        for (int i = 0; i < Math.min(lines.length, MAX_LINES); i++) {
            String line = lines[i].strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] c = line.split(line.contains("\t") ? "\t" : ",", 4);
            String first = SearchService.normalize(c[0]);
            if (i == 0 && (first.startsWith("huyen") || first.startsWith("quan") || first.startsWith("dia ban"))) {
                continue; // dòng tiêu đề
            }
            if (c.length < 2 || c[1].isBlank()) {
                errors.add("Dòng " + (i + 1) + ": thiếu tên trường – \"" + abbreviate(line) + "\"");
                continue;
            }
            District district = districts.get(first);
            if (district == null) {
                errors.add("Dòng " + (i + 1) + ": không nhận ra huyện \"" + abbreviate(c[0].strip()) + "\"");
                continue;
            }
            String name = c[1].strip();
            if (name.length() > 200) {
                errors.add("Dòng " + (i + 1) + ": tên trường quá dài");
                continue;
            }
            String key = SearchService.normalize(name);
            if (!seen.add(key) || schoolRepository.findFirstByNameAndLevel(name, level).isPresent()) {
                duplicates++;
                continue;
            }
            String ownership = c.length > 2 && !c[2].isBlank() ? c[2].strip() : "Công lập";
            String note = c.length > 3 && !c[3].isBlank() ? abbreviateTo(c[3].strip(), 1000) : null;
            School school = new School(name, level, district, abbreviateTo(ownership, 50), null, note);
            // Đánh dấu "đã sửa tay" để các bước đồng bộ dữ liệu tự động không ghi đè.
            school.edit(name, level, district, school.getOwnership(), null, note);
            schoolRepository.save(school);
            added++;
        }
        return new Result(added, duplicates, errors);
    }

    /** Tra huyện theo nhiều cách viết: "Thanh Hà", "Huyện Thanh Hà", "thanh-ha", "TP Hải Dương"... */
    private Map<String, District> districtIndex() {
        Map<String, District> map = new HashMap<>();
        for (District d : districtRepository.findAllByOrderBySortOrderAsc()) {
            map.put(SearchService.normalize(d.getName()), d);
            map.put(SearchService.normalize(d.getFullName()), d);
            map.put(SearchService.normalize(d.getSlug().replace('-', ' ')), d);
            map.put(d.getSlug(), d);
            String type = SearchService.normalize(d.getType());
            if (type.startsWith("thanh pho")) {
                map.put("tp " + SearchService.normalize(d.getName()), d);
                map.put("tp. " + SearchService.normalize(d.getName()), d);
            }
            if (type.startsWith("thi xa")) {
                map.put("tx " + SearchService.normalize(d.getName()), d);
            }
        }
        return map;
    }

    private static String abbreviate(String s) {
        return abbreviateTo(s, 60);
    }

    private static String abbreviateTo(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
