package com.haiduong.config;

import java.util.Map;

/**
 * Toạ độ (gần đúng) trung tâm hành chính cũ của từng huyện / thị xã / thành phố,
 * dùng để đặt điểm đánh dấu trên bản đồ trang Địa lý. Khoá là slug của District.
 */
public final class DistrictLocations {

    private DistrictLocations() {
    }

    /** slug → {vĩ độ, kinh độ} */
    public static final Map<String, double[]> CENTERS = Map.ofEntries(
            Map.entry("tp-hai-duong", new double[]{20.9409, 106.3330}),
            Map.entry("chi-linh", new double[]{21.1087, 106.3853}),
            Map.entry("kinh-mon", new double[]{21.0040, 106.5050}),
            Map.entry("binh-giang", new double[]{20.9065, 106.1520}),
            Map.entry("cam-giang", new double[]{20.9480, 106.2290}),
            Map.entry("gia-loc", new double[]{20.8715, 106.2960}),
            Map.entry("kim-thanh", new double[]{20.9660, 106.5250}),
            Map.entry("nam-sach", new double[]{20.9930, 106.3400}),
            Map.entry("ninh-giang", new double[]{20.7300, 106.3940}),
            Map.entry("thanh-ha", new double[]{20.8980, 106.4260}),
            Map.entry("thanh-mien", new double[]{20.7870, 106.2380}),
            Map.entry("tu-ky", new double[]{20.8160, 106.4060})
    );
}
