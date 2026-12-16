package com.supdevinci.rebelalliancemissionplanner.model;

import java.util.List;

// equipage = identifiants des personnages. Une Mission invalide ne peut pas être construite.
public record Mission (int id, String nom, int idPlanete, int idVaisseau, List<Integer> equipage){
    public Mission {
        if (nom == null || nom.isBlank()){
            throw new IllegalArgumentException("Le nom de la mission " + id + " est obligatoire");
        }
        if (equipage == null || equipage.isEmpty()){
            throw new IllegalArgumentException("L'équipage de la mission « " + nom + " » ne peut pas être vide");
        }
        equipage = List.copyOf(equipage);
    }
}
