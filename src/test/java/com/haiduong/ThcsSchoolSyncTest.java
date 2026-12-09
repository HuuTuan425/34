package com.haiduong;

import com.haiduong.config.ThcsSchoolSync;
import com.haiduong.model.School;
import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.SchoolRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ThcsSchoolSyncTest {

    @Autowired
    ThcsSchoolSync sync;

    @Autowired
    SchoolRepository repo;

    @Test
    void allThcsLoadedWithoutDuplicates() {
        sync.sync(); // chạy lại không sinh trùng
        List<School> thcs = repo.findAll().stream()
                .filter(s -> s.getLevel() == SchoolLevel.THCS && s.getNote() != null && s.getNote().startsWith("Mã trường"))
                .toList();
        assertThat(thcs).hasSize(260);

        Map<String, Long> perDistrict = thcs.stream()
                .collect(Collectors.groupingBy(s -> s.getDistrict().getSlug(), Collectors.counting()));
        assertThat(perDistrict).hasSize(12);
        assertThat(perDistrict.get("tp-hai-duong")).isEqualTo(25);
        assertThat(perDistrict.get("ninh-giang")).isEqualTo(29);

        long distinct = thcs.stream().map(s -> s.getDistrict().getSlug() + "|" + s.getName()).distinct().count();
        assertThat(distinct).isEqualTo(260);
        assertThat(thcs).noneMatch(s -> s.getName().startsWith("Trường") || s.getName().contains("amp;"));
    }
}
