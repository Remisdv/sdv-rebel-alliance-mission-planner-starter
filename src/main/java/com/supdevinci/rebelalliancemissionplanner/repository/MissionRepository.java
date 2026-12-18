package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface MissionRepository {

    List<Mission> getMissions();
    Optional<Mission> getMissionById(int id);

    Mission createMission(Mission mission);
    void updateMission(Mission missionModifiee);

    void deleteMission(int id);
}
