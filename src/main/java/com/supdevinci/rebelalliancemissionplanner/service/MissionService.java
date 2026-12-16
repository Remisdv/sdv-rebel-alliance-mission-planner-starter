package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public interface MissionService {

    List<Mission> getMissions();
    Optional<Mission> getMission(int id);

    void createMissionService(int id, String nom, Planete planete, Vaisseau vaisseau, List<Personnage> equipage);
    void updateMissionService(int idMission, String nom, Planete planete, Vaisseau vaisseau, List<Personnage> equipage);

    void deleteMissionService(int id);
}
