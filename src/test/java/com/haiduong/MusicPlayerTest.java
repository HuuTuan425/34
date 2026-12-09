package com.haiduong;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

class MusicPlayerTest {

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    class DefaultSong {
        @Autowired
        MockMvc mvc;

        @Test
        void musicPlayerOffByDefault() throws Exception {
            mvc.perform(get("/"))
                    .andExpect(content().string(not(containsString("music-player"))))
                    .andExpect(content().string(not(containsString("hat-trong-quan.mp3"))));
        }
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @TestPropertySource(properties = "app.music.src=/audio/khong-ton-tai.mp3")
    class WithoutFile {
        @Autowired
        MockMvc mvc;

        @Test
        void playerHiddenWhenFileMissing() throws Exception {
            mvc.perform(get("/")).andExpect(content().string(not(containsString("music-player"))));
        }
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @TestPropertySource(properties = {"app.music.src=https://example.com/bai-hat.mp3", "app.music.title=Bài thử"})
    class WithFile {
        @Autowired
        MockMvc mvc;

        @Test
        void playerShownOnEveryPage() throws Exception {
            for (String url : new String[]{"/", "/lich-su", "/huyen/chi-linh", "/truong-hoc"}) {
                mvc.perform(get(url))
                        .andExpect(content().string(containsString("id=\"music-player\"")))
                        .andExpect(content().string(containsString("https://example.com/bai-hat.mp3")))
                        .andExpect(content().string(containsString("Bài thử")));
            }
        }
    }
}
