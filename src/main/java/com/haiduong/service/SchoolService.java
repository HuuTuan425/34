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

@Service
public class SchoolService {

    private final SchoolRepository schoolRepository;
    private final DistrictRepository districtRepository;

    public SchoolService(SchoolRepository schoolRepository, DistrictRepository districtRepository) {
        this.schoolRepository = schoolRepository;
        this.districtRepository = districtRepository;
    }

    public List<School> search(SchoolLevel level, String districtSlug, String keyword) {
        District district = (districtSlug == null || districtSlug.isBlank())
                ? null
                : districtRepository.findBySlug(districtSlug).orElse(null);
        String kw = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        return schoolRepository.search(level, district, kw);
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

    @Transactional
    public void delete(Long id) {
        schoolRepository.deleteById(id);
    }
}
