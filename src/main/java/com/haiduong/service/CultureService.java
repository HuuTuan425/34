package com.haiduong.service;

import com.haiduong.model.HistoryEvent;
import com.haiduong.model.Person;
import com.haiduong.model.Specialty;
import com.haiduong.model.TouristSite;
import com.haiduong.repository.HistoryEventRepository;
import com.haiduong.repository.PersonRepository;
import com.haiduong.repository.SpecialtyRepository;
import com.haiduong.repository.TouristSiteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/** Đặc sản, du lịch, nhân vật tiêu biểu và mốc lịch sử (xem + quản trị). */
@Service
public class CultureService {

    private final SpecialtyRepository specialtyRepository;
    private final TouristSiteRepository touristSiteRepository;
    private final PersonRepository personRepository;
    private final HistoryEventRepository historyRepository;

    public CultureService(SpecialtyRepository specialtyRepository,
                          TouristSiteRepository touristSiteRepository,
                          PersonRepository personRepository,
                          HistoryEventRepository historyRepository) {
        this.specialtyRepository = specialtyRepository;
        this.touristSiteRepository = touristSiteRepository;
        this.personRepository = personRepository;
        this.historyRepository = historyRepository;
    }

    // ---------- Xem ----------
    public List<Specialty> getSpecialties() {
        return specialtyRepository.findAll(Sort.by("id"));
    }

    public List<TouristSite> getTouristSites() {
        return touristSiteRepository.findAll(Sort.by("id"));
    }

    public List<Person> getPeople() {
        return personRepository.findAllByOrderBySortOrderAsc();
    }

    public List<HistoryEvent> getHistory() {
        return historyRepository.findAll(Sort.by("sortOrder", "id"));
    }

    public Optional<Specialty> findSpecialty(Long id) {
        return specialtyRepository.findById(id);
    }

    public Optional<TouristSite> findSite(Long id) {
        return touristSiteRepository.findById(id);
    }

    public Optional<Person> findPerson(Long id) {
        return personRepository.findById(id);
    }

    public Optional<HistoryEvent> findHistory(Long id) {
        return historyRepository.findById(id);
    }

    // ---------- Quản trị ----------
    @Transactional
    public Specialty save(Specialty s) {
        return specialtyRepository.save(s);
    }

    @Transactional
    public TouristSite save(TouristSite s) {
        return touristSiteRepository.save(s);
    }

    @Transactional
    public Person save(Person p) {
        return personRepository.save(p);
    }

    @Transactional
    public HistoryEvent save(HistoryEvent h) {
        return historyRepository.save(h);
    }

    @Transactional
    public void deleteSpecialty(Long id) {
        specialtyRepository.deleteById(id);
    }

    @Transactional
    public void deleteSite(Long id) {
        touristSiteRepository.deleteById(id);
    }

    @Transactional
    public void deletePerson(Long id) {
        personRepository.deleteById(id);
    }

    @Transactional
    public void deleteHistory(Long id) {
        historyRepository.deleteById(id);
    }
}
