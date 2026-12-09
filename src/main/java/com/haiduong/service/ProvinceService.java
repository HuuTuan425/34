package com.haiduong.service;

import com.haiduong.model.GeographySection;
import com.haiduong.model.HistoryEvent;
import com.haiduong.model.ProvinceFact;
import com.haiduong.repository.GeographySectionRepository;
import com.haiduong.repository.HistoryEventRepository;
import com.haiduong.repository.ProvinceFactRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

/** Thông tin chung của tỉnh: tổng quan, địa lý, lịch sử. */
@Service
public class ProvinceService {

    private final ProvinceFactRepository factRepository;
    private final GeographySectionRepository geographyRepository;
    private final HistoryEventRepository historyRepository;

    public ProvinceService(ProvinceFactRepository factRepository,
                           GeographySectionRepository geographyRepository,
                           HistoryEventRepository historyRepository) {
        this.factRepository = factRepository;
        this.geographyRepository = geographyRepository;
        this.historyRepository = historyRepository;
    }

    public List<ProvinceFact> getFacts() {
        return factRepository.findAll(Sort.by("sortOrder"));
    }

    public List<GeographySection> getGeography() {
        return geographyRepository.findAll(Sort.by("sortOrder"));
    }

    public List<HistoryEvent> getHistory() {
        return historyRepository.findAllByOrderBySortOrderAsc();
    }
}
