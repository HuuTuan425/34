package com.haiduong.service;

import com.haiduong.dto.SchoolForm;
import com.haiduong.model.District;
import com.haiduong.model.School;
import com.haiduong.model.SchoolLevel;
import com.haiduong.repository.DistrictRepository;
import com.haiduong.repository.SchoolRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

@Service
public class SchoolService {

    private final SchoolRepository schoolRepository;
    private final DistrictRepository districtRepository;

    public SchoolService(SchoolRepository schoolRepository, DistrictRepository districtRepository) {
        this.schoolRepository = schoolRepository;
        this.districtRepository = districtRepository;
    }

    public static final int PAGE_SIZE = 30;

    public Page<School> search(SchoolLevel level, String districtSlug, String keyword, int page) {
        District district = (districtSlug == null || districtSlug.isBlank())
                ? null
                : districtRepository.findBySlug(districtSlug).orElse(null);
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return schoolRepository.search(level, district, kw, PageRequest.of(Math.max(page, 0), PAGE_SIZE));
    }

    public long countByLevel(SchoolLevel level) {
        return schoolRepository.countByLevel(level);
    }

    public List<School> findByDistrictAndLevel(District district, SchoolLevel level) {
        return schoolRepository.findByDistrictAndLevelOrderByNameAsc(district, level);
    }

    @Transactional
    public School create(SchoolForm form) {
        District district = districtRepository.findById(form.getDistrictId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy huyện/thị/thành"));
        School school = new School(form.getName().trim(), form.getLevel(), district,
                form.getOwnership(), form.getAddress(), form.getNote());
        return schoolRepository.save(school);
    }

    public Optional<School> findById(Long id) {
        return schoolRepository.findById(id).filter(s -> !s.isHidden());
    }

    @Transactional
    public School update(Long id, SchoolForm form) {
        School school = findById(id).orElseThrow(() -> new IllegalArgumentException("Không tìm thấy trường"));
        District district = districtRepository.findById(form.getDistrictId())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy huyện/thị/thành"));
        school.edit(form.getName().trim(), form.getLevel(), district, form.getOwnership(),
                form.getAddress(), form.getNote());
        return school;
    }

    /** Xoá = ẩn khỏi trang web (để bước đồng bộ dữ liệu không thêm lại). */
    @Transactional
    public void delete(Long id) {
        schoolRepository.findById(id).ifPresent(School::hide);
    }
}
