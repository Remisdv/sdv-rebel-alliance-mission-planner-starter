package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;

public record PlaneteDto(int id, String nom) {
    public static PlaneteDto from(Planete planete){
        return new PlaneteDto(planete.id(), planete.nom());
    }
}
