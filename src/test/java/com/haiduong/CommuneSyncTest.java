package com.haiduong;

import com.haiduong.config.CommuneSync;
import com.haiduong.model.Commune;
import com.haiduong.repository.CommuneRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

@SpringBootTest
@AutoConfigureMockMvc
class CommuneSyncTest {

    @Autowired
    CommuneSync sync;

    @Autowired
    CommuneRepository repo;

    @Autowired
    MockMvc mvc;

    @Test
    void all207CommunesLoadedIdempotently() {
        sync.sync(); // chạy lại không sinh trùng
        List<Commune> all = repo.findAll();
        assertThat(all).hasSize(207);

        Map<String, Long> byType = all.stream().collect(Collectors.groupingBy(Commune::getType, Collectors.counting()));
        assertThat(byType).containsEntry("Phường", 46L).containsEntry("Thị trấn", 10L).containsEntry("Xã", 151L);

        Map<String, Long> byDistrict = all.stream()
                .collect(Collectors.groupingBy(c -> c.getDistrict().getSlug(), Collectors.counting()));
        assertThat(byDistrict).hasSize(12).containsEntry("tp-hai-duong", 24L).containsEntry("kinh-mon", 22L);
    }

    @Test
    void districtPageListsCommunes() throws Exception {
        mvc.perform(get("/huyen/thanh-mien"))
                .andExpect(content().string(containsString("Chi Lăng Nam")))
                .andExpect(content().string(containsString("1 thị trấn, 16 xã")));
        mvc.perform(get("/tong-quan"))
                .andExpect(content().string(containsString("18 phường, 6 xã")));
    }

    @Test
    void districtPageShowsHistoryAndCulture() throws Exception {
        mvc.perform(get("/huyen/nam-sach"))
                .andExpect(content().string(containsString("Lịch sử – văn hoá")))
                .andExpect(content().string(containsString("Lưỡng quốc Trạng nguyên")))
                .andExpect(content().string(containsString("Gốm Chu Đậu")));
        mvc.perform(get("/huyen/ninh-giang"))
                .andExpect(content().string(containsString("Khúc Thừa Dụ")));
    }
}
