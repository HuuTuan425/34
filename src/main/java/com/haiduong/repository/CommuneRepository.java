package com.haiduong.repository;

import com.haiduong.model.Commune;
import com.haiduong.model.District;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface CommuneRepository extends JpaRepository<Commune, Long> {

    List<Commune> findByDistrictOrderBySortOrderAsc(District district);

    Optional<Commune> findByCode(String code);

    /** Số đơn vị cấp xã theo từng huyện: [slug, loại, số lượng]. */
    @Query("select c.district.slug, c.type, count(c) from Commune c group by c.district.slug, c.type")
    List<Object[]> countByDistrictAndType();
}
