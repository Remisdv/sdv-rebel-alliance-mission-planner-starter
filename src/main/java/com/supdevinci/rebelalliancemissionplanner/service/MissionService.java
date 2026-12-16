package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;
import java.util.Optional;

public interface MissionService {

    List<Mission> getMissions();
    Optional<Mission> getMission(int id);

    Mission createMissionService(String nom, int idPlanete, int idVaisseau, List<Integer> idsEquipage);
    void updateMissionService(int idMission, String nom, int idPlanete, int idVaisseau, List<Integer> idsEquipage);

    void deleteMissionService(int id);
}
