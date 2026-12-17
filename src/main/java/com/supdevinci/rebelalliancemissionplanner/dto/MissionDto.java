package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import java.util.List;

public record MissionDto(int id, String nom, int idPlanete, int idVaisseau, List<Integer> equipage) {
    public static MissionDto from(Mission mission) {
        return new MissionDto(mission.id(), mission.nom(), mission.idPlanete(), mission.idVaisseau(), mission.equipage());
    }
}
