package com.supdevinci.rebelalliancemissionplanner.exception;

// R1 : planète, vaisseau, personnage ou mission absent.
public class ElementIntrouvableException extends MissionPlannerException {

    public ElementIntrouvableException(String type, int id) {
        super("Aucun(e) " + type + " d'identifiant " + id);
    }
}
