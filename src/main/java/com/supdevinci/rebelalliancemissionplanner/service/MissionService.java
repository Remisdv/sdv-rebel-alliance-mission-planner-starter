package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionDto;

import java.util.List;
import java.util.Optional;

public interface MissionService {

    List<MissionDto> getMissions();
    Optional<MissionDto> getMission(int id);

    MissionDto createMissionService(MissionDto missionDto);
    MissionDto updateMissionService(int id, MissionDto missionDto);

    void deleteMissionService(int id);
    void toggleMission(int id);
}
