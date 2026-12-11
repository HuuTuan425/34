package com.haiduong.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class LoginAttemptServiceTest {

    /** Đồng hồ giả để thử hết hạn khoá. */
    static class MutableClock extends Clock {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        @Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    @Test
    void locksIpAfterFiveFailuresAndUnlocksLater() {
        MutableClock clock = new MutableClock();
        LoginAttemptService s = new LoginAttemptService(clock);
        for (int i = 0; i < 4; i++) {
            s.loginFailed("1.2.3.4", "user" + i);
        }
        assertThat(s.isBlocked("1.2.3.4", null)).isFalse();
        s.loginFailed("1.2.3.4", "x");
        assertThat(s.isBlocked("1.2.3.4", null)).isTrue();
        assertThat(s.isBlocked("5.6.7.8", null)).isFalse();

        clock.now = clock.now.plus(Duration.ofMinutes(16));
        assertThat(s.isBlocked("1.2.3.4", null)).isFalse();
    }

    @Test
    void locksUsernameAcrossManyIps() {
        LoginAttemptService s = new LoginAttemptService(new MutableClock());
        for (int i = 0; i < 10; i++) {
            s.loginFailed("10.0.0." + i, "Admin");
        }
        assertThat(s.isBlocked("10.0.0.99", "admin")).isTrue();
        assertThat(s.isBlocked("10.0.0.99", "khac")).isFalse();
    }

    @Test
    void successResetsCounter() {
        LoginAttemptService s = new LoginAttemptService(new MutableClock());
        for (int i = 0; i < 4; i++) {
            s.loginFailed("1.1.1.1", "a");
        }
        s.loginSucceeded("1.1.1.1", "a");
        s.loginFailed("1.1.1.1", "a");
        assertThat(s.isBlocked("1.1.1.1", "a")).isFalse();
    }
}
