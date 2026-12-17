package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.StatutMission;
import org.springframework.stereotype.Repository;

import java.util.*;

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
        return missions.stream().filter(mission -> mission.getId() == id).findFirst();
    }

    @Override
    public Optional<Mission> getMissionByIdVaisseau(int id){
        return missions.stream().filter(mission -> mission.getIdVaisseau() == id).findFirst();
    }

    @Override
    public Mission createMission(Mission mission){
        Mission enregistree = new Mission(++dernierId, mission.getNom(), mission.getIdPlanete(), mission.getIdVaisseau(), mission.getEquipage());
        missions.add(enregistree);
        return enregistree;
    }

    @Override
    public void updateMission(Mission missionModifiee){
        if (getMissionById(missionModifiee.getId()).isEmpty()){
            throw new ElementIntrouvableException("mission", missionModifiee.getId());
        }
        missions.replaceAll(mission -> mission.getId() == missionModifiee.getId() ? missionModifiee : mission);
    }

    @Override
    public void deleteMission(int id){
        if (getMissionById(id).isEmpty()){
            throw new ElementIntrouvableException("mission", id);
        }
        missions.removeIf(mission -> mission.getId() == id);
    }

    @Override
    public void toggleMissionStatut(int id){
        if (getMissionById(id).isEmpty()){
            throw new ElementIntrouvableException("mission", id);
        }
        if (getMissionById(id).get().getStatut() == StatutMission.PLANIFIEE){
            getMissionById(id).get().setStatut(StatutMission.TERMINEE);
        } else {
            getMissionById(id).get().setStatut(StatutMission.PLANIFIEE);
        }
    }
}
