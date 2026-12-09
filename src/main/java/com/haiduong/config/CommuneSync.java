package com.haiduong.config;

import com.haiduong.model.Commune;
import com.haiduong.model.District;
import com.haiduong.repository.CommuneRepository;
import com.haiduong.repository.DistrictRepository;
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
import java.util.Map;

/**
 * Đồng bộ danh sách phường, thị trấn, xã từ {@code src/main/resources/data/communes.csv}.
 *
 * <p>Nguồn: Danh mục hành chính Việt Nam (Tổng cục Thống kê), dữ liệu ngày 01/03/2025 –
 * trạng thái cuối cùng trước khi sáp nhập. Khoá đồng bộ là mã đơn vị hành chính.
 */
@Component
public class CommuneSync {

    static final String CSV = "data/communes.csv";

    record Row(String district, String code, String type, String name) {
    }

    private final CommuneRepository communeRepository;
    private final DistrictRepository districtRepository;

    public CommuneSync(CommuneRepository communeRepository, DistrictRepository districtRepository) {
        this.communeRepository = communeRepository;
        this.districtRepository = districtRepository;
    }

    @Transactional
    public void sync() {
        Map<String, District> districts = new HashMap<>();
        districtRepository.findAll().forEach(d -> districts.put(d.getSlug(), d));

        Map<String, Integer> order = new HashMap<>();
        for (Row row : readCsv()) {
            District district = districts.get(row.district());
            if (district == null) {
                throw new IllegalStateException("Thiếu huyện: " + row.district());
            }
            int sort = order.merge(row.district(), 1, Integer::sum);
            communeRepository.findByCode(row.code()).ifPresentOrElse(
                    c -> c.update(row.type(), row.name(), district, sort),
                    () -> communeRepository.save(new Commune(row.code(), row.type(), row.name(), district, sort)));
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
                if (header) {
                    header = false;
                    continue;
                }
                String[] p = line.split(",", -1);
                if (p.length != 4) {
                    throw new IllegalStateException("Dòng CSV không hợp lệ: " + line);
                }
                rows.add(new Row(p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim()));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return rows;
    }
}
