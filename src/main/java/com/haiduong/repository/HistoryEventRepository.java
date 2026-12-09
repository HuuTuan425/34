package com.haiduong.repository;

import com.haiduong.model.HistoryEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoryEventRepository extends JpaRepository<HistoryEvent, Long> {
    List<HistoryEvent> findAllByOrderBySortOrderAsc();
}
