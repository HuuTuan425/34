package com.haiduong.repository;

import com.haiduong.model.District;
import com.haiduong.model.School;
import com.haiduong.model.SchoolLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SchoolRepository extends JpaRepository<School, Long> {

    /** Tìm trường đang hiển thị (bỏ qua trường quản trị viên đã xoá). */
    @Query(value = """
            select s from School s
            where (s.hidden is null or s.hidden = false)
              and (:level is null or s.level = :level)
              and (:district is null or s.district = :district)
              and (:keyword is null or lower(s.name) like lower(concat('%', :keyword, '%')))
            order by s.district.sortOrder, s.name
            """,
            countQuery = """
            select count(s) from School s
            where (s.hidden is null or s.hidden = false)
              and (:level is null or s.level = :level)
              and (:district is null or s.district = :district)
              and (:keyword is null or lower(s.name) like lower(concat('%', :keyword, '%')))
            """)
    Page<School> search(@Param("level") SchoolLevel level,
                        @Param("district") District district,
                        @Param("keyword") String keyword,
                        Pageable pageable);

    @Query("select count(s) from School s where s.level = :level and (s.hidden is null or s.hidden = false)")
    long countByLevel(@Param("level") SchoolLevel level);

    @Query("""
            select s from School s
            where s.district = :district and s.level = :level and (s.hidden is null or s.hidden = false)
            order by s.name
            """)
    List<School> findByDistrictAndLevelOrderByNameAsc(@Param("district") District district,
                                                      @Param("level") SchoolLevel level);

    /** Tìm kiếm chung toàn trang. */
    @Query("""
            select s from School s
            where (s.hidden is null or s.hidden = false)
              and lower(s.name) like lower(concat('%', :keyword, '%'))
            order by s.level, s.name
            """)
    List<School> searchByName(@Param("keyword") String keyword, Pageable pageable);

    /** Dùng cho đồng bộ dữ liệu: tìm cả trường đã ẩn. */
    Optional<School> findFirstByNameAndLevel(String name, SchoolLevel level);

    long countByDistrictAndLevel(District district, SchoolLevel level);

    /** Dùng cho đồng bộ dữ liệu: gồm cả trường đã ẩn. */
    List<School> findAllByDistrictAndLevel(District district, SchoolLevel level);
}
