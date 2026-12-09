package com.haiduong.service;

import com.haiduong.model.Person;
import com.haiduong.model.Specialty;
import com.haiduong.model.TouristSite;
import com.haiduong.repository.PersonRepository;
import com.haiduong.repository.SpecialtyRepository;
import com.haiduong.repository.TouristSiteRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Đặc sản, du lịch và nhân vật tiêu biểu. */
@Service
public class CultureService {

    private final SpecialtyRepository specialtyRepository;
    private final TouristSiteRepository touristSiteRepository;
    private final PersonRepository personRepository;

    public CultureService(SpecialtyRepository specialtyRepository,
                          TouristSiteRepository touristSiteRepository,
                          PersonRepository personRepository) {
        this.specialtyRepository = specialtyRepository;
        this.touristSiteRepository = touristSiteRepository;
        this.personRepository = personRepository;
    }

    public List<Specialty> getSpecialties() {
        return specialtyRepository.findAll();
    }

    public List<TouristSite> getTouristSites() {
        return touristSiteRepository.findAll();
    }

    public List<Person> getPeople() {
        return personRepository.findAllByOrderBySortOrderAsc();
    }
}
