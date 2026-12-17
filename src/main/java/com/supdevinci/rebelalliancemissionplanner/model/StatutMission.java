package com.supdevinci.rebelalliancemissionplanner.model;

public enum StatutMission {

    PLANIFIEE("Planifiée"),
    TERMINEE("Terminée");

    private final String statut;

    StatutMission(String statut) {
        this.statut = statut;
    }

    public String getStatut() {
        return statut;
    }
}
