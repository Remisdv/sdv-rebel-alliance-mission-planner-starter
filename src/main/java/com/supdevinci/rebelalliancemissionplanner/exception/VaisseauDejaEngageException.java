package com.supdevinci.rebelalliancemissionplanner.exception;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

public class VaisseauDejaEngageException extends MissionPlannerException {

    public VaisseauDejaEngageException(Vaisseau vaisseau, Mission missionEnCours) {
        super("Le vaisseau " + vaisseau.nom() + " (" + vaisseau.id() + ") est déjà engagé sur la mission "
                + missionEnCours.getId() + " « " + missionEnCours.getNom() + " »");
    }
}
