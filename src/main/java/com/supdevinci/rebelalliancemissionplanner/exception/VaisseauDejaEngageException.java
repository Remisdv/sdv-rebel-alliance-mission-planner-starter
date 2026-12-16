package com.supdevinci.rebelalliancemissionplanner.exception;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

// R3 : un vaisseau sur une seule mission à la fois.
public class VaisseauDejaEngageException extends MissionPlannerException {

    public VaisseauDejaEngageException(Vaisseau vaisseau, Mission missionEnCours) {
        super("Le vaisseau " + vaisseau.nom() + " (" + vaisseau.id() + ") est déjà engagé sur la mission "
                + missionEnCours.id() + " « " + missionEnCours.nom() + " »");
    }
}
