package com.haiduong.repository;

import com.haiduong.model.District;
import com.haiduong.model.School;
import com.haiduong.model.SchoolLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SchoolRepository extends JpaRepository<School, Long> {

    @Query("""
            select s from School s
            where (:level is null or s.level = :level)
              and (:district is null or s.district = :district)
              and (:keyword is null or lower(s.name) like lower(concat('%', :keyword, '%')))
            order by s.district.sortOrder, s.name
            """)
    List<School> search(@Param("level") SchoolLevel level,
                        @Param("district") District district,
                        @Param("keyword") String keyword);

    long countByLevel(SchoolLevel level);

    java.util.Optional<School> findFirstByNameAndLevel(String name, SchoolLevel level);

    long countByDistrictAndLevel(District district, SchoolLevel level);

    List<School> findByDistrictAndLevelOrderByNameAsc(District district, SchoolLevel level);
}
