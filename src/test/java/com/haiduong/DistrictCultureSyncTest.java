package com.haiduong;

import com.haiduong.config.DistrictCultureSync;
import com.haiduong.repository.DistrictRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@org.springframework.test.context.TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:culturetest")
@DirtiesContext
class DistrictCultureSyncTest {

    @Autowired DistrictRepository districtRepository;
    @Autowired DistrictCultureSync sync;

    @Test
    void oldUntouchedTextIsUpgradedButAdminEditsAreKept() {
        var tuKy = districtRepository.findBySlug("tu-ky").orElseThrow();
        tuKy.setCulture(DistrictCultureSync.PREVIOUS.get("tu-ky").strip());
        districtRepository.save(tuKy);
        var thanhMien = districtRepository.findBySlug("thanh-mien").orElseThrow();
        thanhMien.setCulture("Tự viết :: Nội dung quản trị viên tự sửa.");
        districtRepository.save(thanhMien);

        sync.sync();

        assertThat(districtRepository.findBySlug("tu-ky").orElseThrow().getCulture()).contains("Trống đồng Hữu Chung");
        assertThat(districtRepository.findBySlug("thanh-mien").orElseThrow().getCulture())
                .isEqualTo("Tự viết :: Nội dung quản trị viên tự sửa.");
    }
}
