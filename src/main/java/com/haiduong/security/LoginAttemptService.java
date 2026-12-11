package com.haiduong.security;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Chống dò mật khẩu: đếm số lần đăng nhập sai theo địa chỉ IP và theo tên đăng nhập.
 * Sai quá số lần cho phép trong {@link #WINDOW} thì tạm khoá {@link #LOCK} phút.
 * Lưu trong bộ nhớ (đủ cho một máy chủ); khởi động lại thì bộ đếm được làm mới.
 */
@Service
public class LoginAttemptService {

    static final int MAX_PER_IP = 5;
    static final int MAX_PER_USER = 10;
    static final Duration WINDOW = Duration.ofMinutes(15);
    static final Duration LOCK = Duration.ofMinutes(15);
    private static final int MAX_ENTRIES = 10_000;

    private record Counter(int failures, Instant firstFailure, Instant lockedUntil) {}

    private final Map<String, Counter> counters = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    /** true nếu IP hoặc tên đăng nhập đang bị tạm khoá. */
    public boolean isBlocked(String ip, String username) {
        return locked(ipKey(ip)) || (username != null && !username.isBlank() && locked(userKey(username)));
    }

    public void loginFailed(String ip, String username) {
        if (counters.size() > MAX_ENTRIES) {
            cleanup();
        }
        fail(ipKey(ip), MAX_PER_IP);
        if (username != null && !username.isBlank()) {
            fail(userKey(username), MAX_PER_USER);
        }
    }

    public void loginSucceeded(String ip, String username) {
        counters.remove(ipKey(ip));
        if (username != null) {
            counters.remove(userKey(username));
        }
    }

    private boolean locked(String key) {
        Counter c = counters.get(key);
        return c != null && c.lockedUntil() != null && clock.instant().isBefore(c.lockedUntil());
    }

    private void fail(String key, int max) {
        Instant now = clock.instant();
        counters.compute(key, (k, c) -> {
            if (c == null || now.isAfter(c.firstFailure().plus(WINDOW))
                    || (c.lockedUntil() != null && !now.isBefore(c.lockedUntil()))) {
                c = new Counter(0, now, null);
            }
            int failures = c.failures() + 1;
            return new Counter(failures, c.firstFailure(), failures >= max ? now.plus(LOCK) : null);
        });
    }

    private void cleanup() {
        Instant now = clock.instant();
        counters.entrySet().removeIf(e -> {
            Counter c = e.getValue();
            Instant end = c.lockedUntil() != null ? c.lockedUntil() : c.firstFailure().plus(WINDOW);
            return now.isAfter(end);
        });
    }

    private static String ipKey(String ip) {
        return "ip:" + ip;
    }

    private static String userKey(String username) {
        return "user:" + username.strip().toLowerCase(java.util.Locale.ROOT);
    }
}
