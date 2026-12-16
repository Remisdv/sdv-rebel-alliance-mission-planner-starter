package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public interface MissionRepository {

    List<Mission> getMissions();
    Optional<Mission> getMissionById(int id);
    Optional<Mission> getMissionByIdVaisseau(int id);

    void createMission(Mission mission);
    void updateMission(int idMission, Mission missionModifiee);

    void deleteMission(int id);
}
