package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;

import java.util.List;
import java.util.Optional;

public interface PersonnageService {

    List<Personnage> getPersonnages();
    Optional<Personnage> getPersonnage(int id);
}
