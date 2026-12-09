package com.haiduong.repository;

import com.haiduong.model.District;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DistrictRepository extends JpaRepository<District, Long> {
    List<District> findAllByOrderBySortOrderAsc();

    Optional<District> findBySlug(String slug);
}
