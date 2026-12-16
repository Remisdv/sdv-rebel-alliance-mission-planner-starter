package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.springframework.stereotype.Repository;

import java.util.*;

// shortcut: pas thread-safe, à synchroniser quand l'API REST (jour 2) recevra des requêtes en parallèle.
@Repository
public class MissionRepositoryInMemory implements MissionRepository {
    private final List<Mission> missions = new ArrayList<>();
    private int dernierId = 0;

    @Override
    public List<Mission> getMissions(){
        return List.copyOf(missions);
    }

    @Override
    public Optional<Mission> getMissionById(int id){
        return missions.stream().filter(mission -> mission.id() == id).findFirst();
    }

    @Override
    public Optional<Mission> getMissionByIdVaisseau(int id){
        return missions.stream().filter(mission -> mission.idVaisseau() == id).findFirst();
    }

    @Override
    public Mission createMission(Mission mission){
        Mission enregistree = new Mission(++dernierId, mission.nom(), mission.idPlanete(), mission.idVaisseau(), mission.equipage());
        missions.add(enregistree);
        return enregistree;
    }

    @Override
    public void updateMission(int idMission, Mission missionModifiee){
        if (getMissionById(idMission).isEmpty()){
            throw new ElementIntrouvableException("mission", idMission);
        }
        missions.replaceAll(mission -> mission.id() == idMission ? missionModifiee : mission);
    }

    @Override
    public void deleteMission(int id){
        if (getMissionById(id).isEmpty()){
            throw new ElementIntrouvableException("mission", id);
        }
        missions.removeIf(mission -> mission.id() == id);
    }
}
