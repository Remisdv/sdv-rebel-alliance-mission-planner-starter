package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;
import java.util.Optional;

public interface MissionRepository {

    List<Mission> getMissions();
    Optional<Mission> getMissionById(int id);
    Optional<Mission> getMissionByIdVaisseau(int id);

    // Le stockage attribue l'identifiant : l'id reçu est ignoré, la mission enregistrée est renvoyée.
    Mission createMission(Mission mission);
    void updateMission(int idMission, Mission missionModifiee);

    void deleteMission(int id);
}
