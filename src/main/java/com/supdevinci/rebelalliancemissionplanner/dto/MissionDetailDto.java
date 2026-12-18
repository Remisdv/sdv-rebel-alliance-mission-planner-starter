package com.supdevinci.rebelalliancemissionplanner.dto;

import java.util.List;

// Réponse de l'API pour une mission : les références sont résolues en noms grâce au catalogue.
public record MissionDetailDto(int id, String nom, String statut, PlaneteDto planete, VaisseauDto vaisseau,
                               List<PersonnageDto> equipage) {
}
