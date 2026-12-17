package com.supdevinci.rebelalliancemissionplanner.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class Mission {
    private int id;
    private String nom;
    private int idPlanete;
    private int idVaisseau;
    private List<Integer> equipage;
    private StatutMission statut;

    public Mission(int id, String nom, int idPlanete, int idVaisseau, List<Integer> equipage) {
        this.id = id;
        this.nom = nom;
        this.idPlanete = idPlanete;
        this.idVaisseau = idVaisseau;
        this.statut = StatutMission.PLANIFIEE;

        if (nom == null || nom.isBlank()){
            throw new IllegalArgumentException("Le nom de la mission " + id + " est obligatoire");
        }
        if (equipage == null || equipage.isEmpty()){
            throw new IllegalArgumentException("L'équipage de la mission « " + nom + " » ne peut pas être vide");
        }
        this.equipage = List.copyOf(equipage);
    }
}
