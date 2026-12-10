package com.haiduong.config;

import com.haiduong.model.District;
import com.haiduong.model.School;
import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.DistrictRepository;
import com.haiduong.repository.SchoolRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * Danh sách trường THPT của tỉnh Hải Dương (trước sáp nhập) và bước đồng bộ vào CSDL.
 *
 * <p>Nguồn:
 * <ul>
 *   <li>Công lập: Bảng điểm chuẩn các trường công lập tuyển sinh lớp 10 năm học 2024-2025
 *       (QĐ 1251 ngày 19/6/2024) và 2025-2026 (QĐ 1088 ngày 18/6/2025) của Sở GD&amp;ĐT Hải Dương.
 *       Bảng xếp trường theo từng huyện.</li>
 *   <li>Tư thục: báo Hải Dương/Hải Phòng (2024) và danh sách mã trường THPT của tỉnh.</li>
 * </ul>
 *
 * <p>Đồng bộ theo kiểu "thêm hoặc cập nhật" theo tên trường: không xoá trường do người dùng tự thêm.
 */
@Component
public class ThptSchoolSync {

    static final String CONG_LAP = "Công lập";
    static final String CHUYEN = "Chuyên";
    static final String TU_THUC = "Tư thục";

    private static final String MA_TRUONG =
            "Có trong danh sách mã trường THPT của tỉnh; cần xác minh tình trạng hoạt động hiện nay";

    /** slug huyện, tên trường, loại hình, ghi chú */
    record Row(String district, String name, String ownership, String note) {
    }

    /** Đổi tên các bản ghi cũ cho đúng tên chính thức. */
    private static final Map<String, String> RENAMES = Map.of(
            "THPT Marie Curie", "THCS & THPT Marie Curie");

    static final List<Row> SCHOOLS = List.of(
            // ---------------- TP Hải Dương
            new Row("tp-hai-duong", "THPT Chuyên Nguyễn Trãi", CHUYEN, "Trường THPT chuyên của tỉnh, thành lập năm 1959"),
            new Row("tp-hai-duong", "THPT Hồng Quang", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 24,30 – cao nhất tỉnh"),
            new Row("tp-hai-duong", "THPT Nguyễn Văn Cừ", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 21,40"),
            new Row("tp-hai-duong", "THPT Nguyễn Du", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 21,45"),
            new Row("tp-hai-duong", "THPT Thành Đông", TU_THUC, "Trường THPT tư thục đầu tiên của tỉnh, thành lập năm 1997"),
            new Row("tp-hai-duong", "THPT Chu Văn An", TU_THUC, null),
            new Row("tp-hai-duong", "THPT Lương Thế Vinh", TU_THUC, "Trường tư thục tuyển sinh lớp 10 đông nhất (hơn 700 học sinh/năm)"),
            new Row("tp-hai-duong", "THPT Ái Quốc", TU_THUC, null),
            new Row("tp-hai-duong", "THCS & THPT Marie Curie", TU_THUC, null),
            new Row("tp-hai-duong", "THCS & THPT Marie Curie II", TU_THUC, "Phường Thanh Bình, bắt đầu tuyển sinh năm học 2024-2025"),
            new Row("tp-hai-duong", "Tiểu học, THCS và THPT Nam Hải Dương", TU_THUC, "Xã Liên Hồng, bắt đầu tuyển sinh năm học 2024-2025"),
            new Row("tp-hai-duong", "THPT Nguyễn Bỉnh Khiêm", TU_THUC, MA_TRUONG),
            new Row("tp-hai-duong", "THPT Hoàng Văn Thụ", "Chưa rõ",
                    "Có trong danh sách mã trường, nhưng không có trong bảng điểm chuẩn công lập 2024-2025; cần xác minh"),

            // ---------------- TP Chí Linh
            new Row("chi-linh", "THPT Chí Linh", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 21,10"),
            new Row("chi-linh", "THPT Phả Lại", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 17,35"),
            new Row("chi-linh", "THPT Trần Phú", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 17,40"),
            new Row("chi-linh", "THPT Bến Tắm", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 16,40"),
            new Row("chi-linh", "THPT Nguyễn Thị Duệ", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 13,65"),
            new Row("chi-linh", "THPT Sao Đỏ", TU_THUC, "Thành lập giai đoạn 2010-2020; cần xác minh địa bàn"),

            // ---------------- TX Kinh Môn
            new Row("kinh-mon", "THPT Kinh Môn", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 17,60"),
            new Row("kinh-mon", "THPT Phúc Thành", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 17,65"),
            new Row("kinh-mon", "THPT Nhị Chiểu", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 17,65"),
            new Row("kinh-mon", "THPT Kinh Môn II", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 17,85"),
            new Row("kinh-mon", "THPT Trần Quang Khải", TU_THUC, MA_TRUONG),
            new Row("kinh-mon", "THPT Quang Thành", TU_THUC, MA_TRUONG),

            // ---------------- Kim Thành
            new Row("kim-thanh", "THPT Kim Thành", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 15,40"),
            new Row("kim-thanh", "THPT Đồng Gia", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,70"),
            new Row("kim-thanh", "THPT Kim Thành II", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 17,90"),
            new Row("kim-thanh", "THPT Phú Thái", TU_THUC, MA_TRUONG),

            // ---------------- Nam Sách
            new Row("nam-sach", "THPT Nam Sách", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 21,30"),
            new Row("nam-sach", "THPT Mạc Đĩnh Chi", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,45"),
            new Row("nam-sach", "THPT Nam Sách II", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 19,30"),
            new Row("nam-sach", "THPT Phan Bội Châu", TU_THUC, MA_TRUONG),

            // ---------------- Thanh Hà
            new Row("thanh-ha", "THPT Thanh Hà", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 20,15"),
            new Row("thanh-ha", "THPT Hà Bắc", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,05"),
            new Row("thanh-ha", "THPT Hà Đông", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 16,75"),
            new Row("thanh-ha", "THPT Thanh Bình", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 17,20"),

            // ---------------- Tứ Kỳ
            new Row("tu-ky", "THPT Tứ Kỳ", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 19,95"),
            new Row("tu-ky", "THPT Cầu Xe", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,05"),
            new Row("tu-ky", "THPT Hưng Đạo", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,75"),
            new Row("tu-ky", "THPT Tứ Kỳ II", TU_THUC, MA_TRUONG),

            // ---------------- Gia Lộc
            new Row("gia-loc", "THPT Gia Lộc", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 20,40"),
            new Row("gia-loc", "THPT Đoàn Thượng", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,80"),
            new Row("gia-loc", "THPT Gia Lộc II", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 19,05"),

            // ---------------- Ninh Giang
            new Row("ninh-giang", "THPT Ninh Giang", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 19,55"),
            new Row("ninh-giang", "THPT Quang Trung", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,65"),
            new Row("ninh-giang", "THPT Khúc Thừa Dụ", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,00"),
            new Row("ninh-giang", "THPT Ninh Giang II", TU_THUC, "Tuyển sinh bằng điểm thi lớp 10 THPT công lập toàn tỉnh từ năm học 2021-2022"),
            new Row("ninh-giang", "THPT Hồng Đức", TU_THUC, MA_TRUONG),

            // ---------------- Thanh Miện
            new Row("thanh-mien", "THPT Thanh Miện", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 19,80"),
            new Row("thanh-mien", "THPT Thanh Miện II", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 19,00"),
            new Row("thanh-mien", "THPT Thanh Miện III", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,05"),
            new Row("thanh-mien", "THPT Lê Quý Đôn", TU_THUC, MA_TRUONG),

            // ---------------- Bình Giang
            new Row("binh-giang", "THPT Bình Giang", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 20,65"),
            new Row("binh-giang", "THPT Kẻ Sặt", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,50"),
            new Row("binh-giang", "THPT Đường An", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 19,25"),
            new Row("binh-giang", "THPT Vũ Ngọc Phan", TU_THUC, MA_TRUONG),

            // ---------------- Cẩm Giàng
            new Row("cam-giang", "THPT Cẩm Giàng", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 19,85"),
            new Row("cam-giang", "THPT Tuệ Tĩnh", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 19,55"),
            new Row("cam-giang", "THPT Cẩm Giàng II", CONG_LAP, "Điểm chuẩn NV1 năm 2025: 18,60"),
            new Row("cam-giang", "Tiểu học, THCS và THPT Hưng Phát", TU_THUC, "Khu La A, thị trấn Cẩm Giang; bắt đầu tuyển sinh năm học 2024-2025")
    );

    private final SchoolRepository schoolRepository;
    private final DistrictRepository districtRepository;

    public ThptSchoolSync(SchoolRepository schoolRepository, DistrictRepository districtRepository) {
        this.schoolRepository = schoolRepository;
        this.districtRepository = districtRepository;
    }

    @Transactional
    public void sync() {
        RENAMES.forEach((oldName, newName) ->
                schoolRepository.findFirstByNameAndLevel(oldName, SchoolLevel.THPT).ifPresent(s -> {
                    if (!s.isLocked() && schoolRepository.findFirstByNameAndLevel(newName, SchoolLevel.THPT).isEmpty()) {
                        s.update(newName, s.getDistrict(), s.getOwnership(), s.getNote());
                    }
                }));

        for (Row row : SCHOOLS) {
            District district = districtRepository.findBySlug(row.district())
                    .orElseThrow(() -> new IllegalStateException("Thiếu huyện: " + row.district()));
            schoolRepository.findFirstByNameAndLevel(row.name(), SchoolLevel.THPT).ifPresentOrElse(
                    s -> { if (!s.isLocked()) s.update(row.name(), district, row.ownership(), row.note()); },
                    () -> schoolRepository.save(new School(row.name(), SchoolLevel.THPT, district,
                            row.ownership(), null, row.note())));
        }
    }
}
