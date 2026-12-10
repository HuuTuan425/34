package com.haiduong.service;

import com.haiduong.model.Commune;
import com.haiduong.repository.CommuneRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Đối chiếu xã/phường/thị trấn cũ của Hải Dương với xã/phường mới thuộc TP Hải Phòng (từ 01/7/2025).
 * Dữ liệu tĩnh trong {@code data/merger.csv}, nạp một lần khi khởi động.
 */
@Service
public class MergerService {

    /** Xã/phường mới sau sáp nhập. */
    public record NewUnit(String code, String type, String name, Double areaKm2) {
        public String getFullName() {
            return type + " " + name;
        }
    }

    /** Một xã cũ nhập (toàn bộ hoặc một phần) vào một đơn vị mới. */
    public record Link(Commune commune, NewUnit unit, boolean partial) {
    }

    /** Một đơn vị mới cùng các xã cũ hợp thành. */
    public record Group(NewUnit unit, List<Link> parts) {
        /** Các huyện cũ có xã nhập vào đơn vị này. */
        public String getOldDistricts() {
            return parts.stream().map(l -> l.commune().getDistrict().getFullName())
                    .collect(Collectors.toCollection(LinkedHashSet::new)).stream()
                    .collect(Collectors.joining(", "));
        }

        /** Chuỗi để lọc trên trang (đã bỏ dấu). */
        public String getSearchText() {
            StringBuilder sb = new StringBuilder(unit.getFullName());
            parts.forEach(l -> sb.append(' ').append(l.commune().getFullName())
                    .append(' ').append(l.commune().getDistrict().getFullName()));
            return SearchService.normalize(sb.toString());
        }
    }

    private record Row(String oldCode, String newCode, boolean partial) {
    }

    private static final Collator VI = Collator.getInstance(Locale.forLanguageTag("vi"));

    private final CommuneRepository communeRepository;
    private final Map<String, NewUnit> units = new LinkedHashMap<>();
    private final List<Row> rows = new ArrayList<>();

    public MergerService(CommuneRepository communeRepository) {
        this.communeRepository = communeRepository;
        load();
    }

    private void load() {
        var res = new ClassPathResource("data/merger.csv");
        try (var in = new BufferedReader(new InputStreamReader(res.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#") || line.startsWith("ma_cu,")) {
                    continue;
                }
                String[] c = line.split(",", -1);
                Double area = c[5].isBlank() ? null : Double.valueOf(c[5]);
                units.putIfAbsent(c[3], new NewUnit(c[3], c[1], c[2], area));
                rows.add(new Row(c[0], c[3], "1".equals(c[4])));
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Không đọc được data/merger.csv", e);
        }
    }

    public int countNewUnits() {
        return units.size();
    }

    public Optional<NewUnit> findUnit(String code) {
        return Optional.ofNullable(units.get(code));
    }

    public List<NewUnit> getUnits() {
        return units.values().stream().sorted(Comparator.comparing(NewUnit::name, VI)).toList();
    }

    /** Tất cả đơn vị mới, sắp theo tên, kèm các xã cũ. */
    @Transactional(readOnly = true)
    public List<Group> getGroups() {
        Map<String, Commune> byCode = communesByCode();
        Map<String, List<Link>> parts = new LinkedHashMap<>();
        for (Row r : rows) {
            Commune c = byCode.get(r.oldCode());
            if (c != null) {
                parts.computeIfAbsent(r.newCode(), k -> new ArrayList<>()).add(new Link(c, units.get(r.newCode()), r.partial()));
            }
        }
        return parts.entrySet().stream()
                .map(e -> new Group(units.get(e.getKey()), sortLinks(e.getValue())))
                .sorted(Comparator.comparing(g -> g.unit().name(), VI))
                .toList();
    }

    /** Đơn vị mới mà xã cũ này nhập vào (có thể nhiều nếu xã bị chia). */
    public List<Link> linksOf(Commune commune) {
        return rows.stream().filter(r -> r.oldCode().equals(commune.getCode()))
                .map(r -> new Link(commune, units.get(r.newCode()), r.partial())).toList();
    }

    /** Các xã cũ khác cùng nhập vào đơn vị mới. */
    @Transactional(readOnly = true)
    public List<Link> partsOf(String newCode, Commune except) {
        Map<String, Commune> byCode = communesByCode();
        return sortLinks(rows.stream().filter(r -> r.newCode().equals(newCode))
                .filter(r -> except == null || !r.oldCode().equals(except.getCode()))
                .filter(r -> byCode.containsKey(r.oldCode()))
                .map(r -> new Link(byCode.get(r.oldCode()), units.get(newCode), r.partial())).toList());
    }

    private Map<String, Commune> communesByCode() {
        return communeRepository.findAll().stream().collect(Collectors.toMap(Commune::getCode, Function.identity()));
    }

    private static List<Link> sortLinks(List<Link> links) {
        return links.stream().sorted(Comparator
                        .comparingInt((Link l) -> l.commune().getDistrict().getSortOrder())
                        .thenComparingInt(l -> l.commune().getSortOrder()))
                .toList();
    }
}
