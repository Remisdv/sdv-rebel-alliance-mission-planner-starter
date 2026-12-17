package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDto;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;

import java.util.List;
import java.util.Optional;

public interface PersonnageService {

    List<PersonnageDto> getPersonnages();
    Optional<PersonnageDto> getPersonnage(int id);
}
