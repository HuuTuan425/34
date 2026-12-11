package com.haiduong.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CommuneInfoSyncTest {

    @Test
    void decodesEscapedText() {
        assertThat(CommuneInfoSync.text("Dòng 1\\nDòng 2 \\\\ x")).isEqualTo("Dòng 1\nDòng 2 \\ x");
        assertThat(CommuneInfoSync.text("")).isNull();
    }

    @Test
    void dataFileCoversAllCommunes() {
        var infos = CommuneInfoSync.read();
        assertThat(infos).hasSize(207);
        assertThat(infos.values().stream().filter(i -> i.lat() != null).count()).isGreaterThan(100);
        assertThat(infos.get("10510").area()).isNotNull();
    }
}
