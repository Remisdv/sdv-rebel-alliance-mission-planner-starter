package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class MissionRepositoryInMemory implements MissionRepository {
    private static List<Mission> missions = new ArrayList<>();
    private static Map<Integer, Mission> missionsParVaisseau = new HashMap<>();

    @Override
    public List<Mission> getMissions(){
        return List.copyOf(missions);
    }

    @Override
    public Optional<Mission> getMissionById(int id){
        return List.copyOf(missions).stream().filter(mission -> mission.id() == id).findFirst();
    }

    @Override
    public Optional<Mission> getMissionByIdVaisseau(int id){
        return missionsParVaisseau.containsKey(id) ? Optional.of(missionsParVaisseau.get(id)) : Optional.empty();
    }

    @Override
    public void createMission(Mission mission){
        missions.add(mission);
        missionsParVaisseau.put(mission.idVaisseau(), mission);
    }

    @Override
    public void updateMission(int idMission, Mission missionModifiee){
        Optional<Mission> missionOld = getMissionById(idMission);
        if (missionOld.isEmpty()){
            throw new IllegalArgumentException("La mission " + idMission + " n'existe pas");
        }
        missions.remove(missionOld);
        missions.add(missionModifiee);
    }

    @Override
    public void deleteMission(int id){
        if (getMissionById(id).isEmpty()){
            throw new IllegalArgumentException("La mission " + id + " n'existe pas");
        }
        missions.removeIf(mission -> mission.id() == id);
    }
}
