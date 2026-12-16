package com.supdevinci.rebelalliancemissionplanner.model;

import org.springframework.web.service.annotation.GetExchange;

import java.util.List;

public record Mission (int id, String nom, int idPlanete, int idVaisseau, List<Integer> equipage){
    public Mission {
        if (nom == null){
            throw new IllegalArgumentException("Le nom de la mission " + id + " est obligatoire");
        }
    }
}
