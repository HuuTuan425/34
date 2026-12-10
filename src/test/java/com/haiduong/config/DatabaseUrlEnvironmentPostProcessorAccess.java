package com.haiduong.config;

import java.util.Map;

/** Cho test gọi phương thức chuyển đổi (package-private). */
public final class DatabaseUrlEnvironmentPostProcessorAccess {
    private DatabaseUrlEnvironmentPostProcessorAccess() {
    }

    public static Map<String, Object> convert(String raw) {
        return DatabaseUrlEnvironmentPostProcessor.toDataSourceProperties(raw);
    }
}
