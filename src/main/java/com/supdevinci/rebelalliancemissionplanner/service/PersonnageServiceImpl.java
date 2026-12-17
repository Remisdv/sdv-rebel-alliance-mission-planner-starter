package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDto;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;

import java.util.List;
import java.util.Optional;

public class PersonnageServiceImpl implements PersonnageService {
    private final PersonnageRepository personnageRepository;

    public PersonnageServiceImpl(PersonnageRepository personnageRepository) {
        this.personnageRepository = personnageRepository;
    }

    @Override
    public List<PersonnageDto> getPersonnages() {
        return personnageRepository.findAll().stream().map(PersonnageDto::from).toList();
    }

    @Override
    public Optional<PersonnageDto> getPersonnage(int id) {
        return personnageRepository.findById(id).map(PersonnageDto::from);
    }
}
