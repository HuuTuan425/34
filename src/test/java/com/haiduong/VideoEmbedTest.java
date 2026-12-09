package com.haiduong;

import com.haiduong.config.VideoProperties;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

class VideoEmbedTest {

    @Test
    void extractsYoutubeIdFromCommonLinks() {
        String id = "dQw4w9WgXcQ";
        assertThat(new VideoProperties("https://www.youtube.com/watch?v=" + id, "x").youtubeId()).isEqualTo(id);
        assertThat(new VideoProperties("https://www.youtube.com/watch?list=abc&v=" + id + "&t=10", "x").youtubeId()).isEqualTo(id);
        assertThat(new VideoProperties("https://youtu.be/" + id + "?si=abc", "x").youtubeId()).isEqualTo(id);
        assertThat(new VideoProperties("https://www.youtube.com/embed/" + id, "x").youtubeId()).isEqualTo(id);
        assertThat(new VideoProperties("https://www.youtube.com/shorts/" + id, "x").youtubeId()).isEqualTo(id);
        assertThat(new VideoProperties(id, "x").youtubeId()).isEqualTo(id);
        assertThat(new VideoProperties("", "x").youtubeId()).isNull();
        assertThat(new VideoProperties("https://example.com/abc", "x").youtubeId()).isNull();
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @TestPropertySource(properties = "app.video.url=")
    class NotConfigured {
        @Autowired
        MockMvc mvc;

        @Test
        void sectionHiddenWhenNoLink() throws Exception {
            mvc.perform(get("/")).andExpect(content().string(not(containsString("yt-player"))));
        }
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    class DefaultSong {
        @Autowired
        MockMvc mvc;

        @Test
        void defaultVideoIsHaiDuongNiemThuongNho() throws Exception {
            mvc.perform(get("/"))
                    .andExpect(content().string(containsString("data-video-id=\"56k31ZGCfPg\"")))
                    .andExpect(content().string(containsString("Hải Dương niềm thương nhớ – Sáng tác: Xuân Trí")));
        }
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @TestPropertySource(properties = {"app.video.url=https://youtu.be/dQw4w9WgXcQ",
            "app.video.title=Hải Dương với niềm thương nhớ"})
    class Configured {
        @Autowired
        MockMvc mvc;

        @Test
        void sectionShownOnHomePage() throws Exception {
            mvc.perform(get("/"))
                    .andExpect(content().string(containsString("Nghe bài hát về Hải Dương")))
                    .andExpect(content().string(containsString("data-video-id=\"dQw4w9WgXcQ\"")))
                    .andExpect(content().string(containsString("Hải Dương với niềm thương nhớ")))
                    .andExpect(content().string(containsString("/js/video.js")));
        }
    }
}
