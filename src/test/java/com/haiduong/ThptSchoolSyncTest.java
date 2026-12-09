package com.haiduong;

import com.haiduong.config.ThptSchoolSync;
import com.haiduong.model.School;
import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.SchoolRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class ThptSchoolSyncTest {

    @Autowired
    ThptSchoolSync sync;

    @Autowired
    SchoolRepository repo;

    @Test
    void fullThptListAndIdempotent() {
        sync.sync(); // chạy lại lần nữa không được sinh trùng
        List<School> thpt = repo.findAll().stream().filter(s -> s.getLevel() == SchoolLevel.THPT).toList();

        assertThat(thpt).hasSize(61);
        assertThat(thpt.stream().map(School::getName).distinct().count()).isEqualTo(61);
        long congLap = thpt.stream()
                .filter(s -> s.getOwnership().equals("Công lập") || s.getOwnership().equals("Chuyên")).count();
        assertThat(congLap).isEqualTo(41);
        assertThat(repo.findFirstByNameAndLevel("THPT Nguyễn Văn Cừ", SchoolLevel.THPT)).isPresent();
        assertThat(repo.findFirstByNameAndLevel("THPT Marie Curie", SchoolLevel.THPT)).isEmpty();
    }
}
