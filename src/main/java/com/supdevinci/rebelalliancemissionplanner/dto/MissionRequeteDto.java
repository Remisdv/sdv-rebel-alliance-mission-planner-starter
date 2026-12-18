package com.supdevinci.rebelalliancemissionplanner.dto;

import java.util.List;

// Corps de requête pour créer ou remplacer une mission : l'identifiant vient de l'URL ou du stockage, jamais du client.
public record MissionRequeteDto(String nom, int idPlanete, int idVaisseau, List<Integer> equipage) {

    public MissionDto toMissionDto(int id) {
        return new MissionDto(id, nom, idPlanete, idVaisseau, equipage);
    }
}
