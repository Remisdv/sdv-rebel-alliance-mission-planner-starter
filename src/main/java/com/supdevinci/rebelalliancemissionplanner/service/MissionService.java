package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionDetailDto;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDto;

import java.util.List;
import java.util.Optional;

public interface MissionService {

    List<MissionDto> getMissions();
    Optional<MissionDto> getMission(int id);

    // Vues pour l'API : planète, vaisseau et équipage avec leurs noms.
    List<MissionDetailDto> getMissionsDetail();
    Optional<MissionDetailDto> getMissionDetail(int id);

    MissionDto createMissionService(MissionDto missionDto);
    MissionDto updateMissionService(int id, MissionDto missionDto);

    void deleteMissionService(int id);

    // R5 : termine la mission et libère son vaisseau.
    MissionDetailDto terminerMission(int id);
}
