package com.haiduong.config;

import com.haiduong.model.Commune;
import com.haiduong.repository.CommuneRepository;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Nạp diện tích, dân số, vị trí, lịch sử, văn hoá, kinh tế của từng xã từ {@code data/commune-info.tsv}.
 *
 * <p>Nguồn: bài Wikipedia tiếng Việt về từng xã, phiên bản trước ngày 01/7/2025 (giấy phép CC BY-SA 4.0),
 * đối chiếu đúng mã đơn vị hành chính; toạ độ bổ sung từ Wikidata (CC0). Chỉ điền ô còn trống –
 * nội dung quản trị viên đã sửa được giữ nguyên.
 *
 * <p>Định dạng: mỗi dòng một xã, các cột cách nhau bằng tab; xuống dòng trong nội dung ghi là {@code \n}.
 */
@Component
public class CommuneInfoSync {

    static final String TSV = "data/commune-info.tsv";

    record Info(String code, Double area, Integer population, Integer year, Double lat, Double lng,
                String wikiTitle, Long wikiRevId, String history, String culture, String economy) {
    }

    private final CommuneRepository communeRepository;

    public CommuneInfoSync(CommuneRepository communeRepository) {
        this.communeRepository = communeRepository;
    }

    @Transactional
    public void sync() {
        Map<String, Info> infos = read();
        for (Commune c : communeRepository.findAll()) {
            Info i = infos.get(c.getCode());
            if (i == null) {
                continue;
            }
            if (c.getAreaKm2() == null) c.setAreaKm2(i.area());
            if (c.getPopulation() == null) {
                c.setPopulation(i.population());
                c.setPopulationYear(i.year());
            }
            if (c.getLat() == null && c.getLng() == null) {
                c.setLat(i.lat());
                c.setLng(i.lng());
            }
            if (c.getHistory() == null) c.setHistory(i.history());
            if (c.getCulture() == null) c.setCulture(i.culture());
            if (c.getEconomy() == null) c.setEconomy(i.economy());
            if (c.getWikiTitle() == null) {
                c.setWikiTitle(i.wikiTitle());
                c.setWikiRevId(i.wikiRevId());
            }
        }
    }

    static Map<String, Info> read() {
        Map<String, Info> map = new HashMap<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new ClassPathResource(TSV).getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = r.readLine()) != null) {
                if (line.startsWith("#") || line.isBlank()) {
                    continue;
                }
                if (header) {
                    header = false;
                    continue;
                }
                String[] f = line.split("\t", -1);
                if (f.length < 11) {
                    continue;
                }
                map.put(f[0], new Info(f[0], dbl(f[1]), integer(f[2]), integer(f[3]), dbl(f[4]), dbl(f[5]),
                        text(f[6]), f[7].isBlank() ? null : Long.valueOf(f[7]), text(f[8]), text(f[9]), text(f[10])));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return map;
    }

    private static Double dbl(String s) {
        return s.isBlank() ? null : Double.valueOf(s);
    }

    private static Integer integer(String s) {
        return s.isBlank() ? null : Integer.valueOf(s);
    }

    /** Giải mã \n và \\ trong ô văn bản. */
    static String text(String s) {
        if (s.isBlank()) {
            return null;
        }
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                b.append(n == 'n' ? '\n' : n);
            } else {
                b.append(ch);
            }
        }
        return b.toString();
    }
}
