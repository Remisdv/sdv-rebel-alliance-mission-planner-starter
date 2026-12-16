package com.supdevinci.rebelalliancemissionplanner.exception;

public class ElementIntrouvableException extends MissionPlannerException {

    public ElementIntrouvableException(String type, int id) {
        super("Aucun(e) " + type + " d'identifiant " + id);
    }
}
