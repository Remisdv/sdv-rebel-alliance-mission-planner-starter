package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;

public record MissionDto(int id, String nom, int idPlanete, int idVaisseau, List<Integer> equipage) {
    public static MissionDto from(Mission mission) {
        return new MissionDto(mission.getId(), mission.getNom(), mission.getIdPlanete(), mission.getIdVaisseau(), mission.getEquipage());
    }
}
