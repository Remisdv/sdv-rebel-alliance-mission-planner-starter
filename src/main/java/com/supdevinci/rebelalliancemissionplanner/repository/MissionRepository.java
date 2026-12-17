package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;
import java.util.Optional;

public interface MissionRepository {

    List<Mission> getMissions();
    Optional<Mission> getMissionById(int id);
    Optional<Mission> getMissionByIdVaisseau(int id);

    Mission createMission(Mission mission);
    void updateMission(Mission missionModifiee);

    void deleteMission(int id);
    void toggleMissionStatut(int id);
}
