package com.supdevinci.rebelalliancemissionplanner.exception;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

public class VaisseauSansPiloteException extends MissionPlannerException {

    public VaisseauSansPiloteException(Vaisseau vaisseau) {
        super("Aucun pilote du vaisseau " + vaisseau.nom() + " (" + vaisseau.id() + ") dans l'équipage. Pilotes possibles : " + vaisseau.pilotes());
    }
}