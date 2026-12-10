package com.haiduong.config;

import com.haiduong.model.District;
import com.haiduong.model.School;
import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.DistrictRepository;
import com.haiduong.repository.SchoolRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Đồng bộ danh sách trường THCS từ file {@code src/main/resources/data/thcs.csv}.
 *
 * <p>Nguồn: danh sách trường THCS kèm mã trường của Bộ GD&amp;ĐT (cập nhật 06/10/2020).
 * Đồng bộ theo kiểu "thêm hoặc cập nhật" theo (huyện, tên trường): không xoá trường do người dùng tự thêm.
 */
@Component
public class ThcsSchoolSync {

    static final String CSV = "data/thcs.csv";

    /** Bản ghi mẫu cũ không có trong danh sách chính thức → xoá (slug huyện, tên). */
    private static final List<String[]> REMOVE = List.of(
            new String[]{"nam-sach", "THCS Mạc Đĩnh Chi"},
            new String[]{"thanh-ha", "THCS thị trấn Thanh Hà"});

    record Row(String district, String name, String code) {
    }

    private final SchoolRepository schoolRepository;
    private final DistrictRepository districtRepository;

    public ThcsSchoolSync(SchoolRepository schoolRepository, DistrictRepository districtRepository) {
        this.schoolRepository = schoolRepository;
        this.districtRepository = districtRepository;
    }

    @Transactional
    public void sync() {
        Map<String, Map<String, School>> existing = new HashMap<>();
        for (District d : districtRepository.findAll()) {
            Map<String, School> byName = new HashMap<>();
            for (School s : schoolRepository.findAllByDistrictAndLevel(d, SchoolLevel.THCS)) {
                byName.put(key(s.getName()), s);
            }
            existing.put(d.getSlug(), byName);
        }

        for (String[] r : REMOVE) {
            School s = existing.getOrDefault(r[0], Map.of()).get(key(r[1]));
            if (s != null && !s.isLocked()) {
                schoolRepository.delete(s);
            }
        }

        for (Row row : readCsv()) {
            District district = districtRepository.findBySlug(row.district())
                    .orElseThrow(() -> new IllegalStateException("Thiếu huyện: " + row.district()));
            String note = "Mã trường: " + row.code();
            School s = existing.get(row.district()).get(key(row.name()));
            if (s != null) {
                if (!s.isLocked()) {
                    s.update(row.name(), district, "Công lập", note);
                }
            } else {
                schoolRepository.save(new School(row.name(), SchoolLevel.THCS, district, "Công lập", null, note));
            }
        }
    }

    static List<Row> readCsv() {
        List<Row> rows = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                new ClassPathResource(CSV).getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = in.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                if (header) { // dòng tiêu đề cột
                    header = false;
                    continue;
                }
                String[] p = line.split(",", -1);
                if (p.length != 3) {
                    throw new IllegalStateException("Dòng CSV không hợp lệ: " + line);
                }
                rows.add(new Row(p[0].trim(), p[1].trim(), p[2].trim()));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return rows;
    }

    private static String key(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}
