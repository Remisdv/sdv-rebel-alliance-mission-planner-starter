package com.supdevinci.rebelalliancemissionplanner.exception;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

// R2 : l'équipage dépasse un pilote + les places passagers.
public class EquipageTropNombreuxException extends MissionPlannerException {

    public EquipageTropNombreuxException(Vaisseau vaisseau, int tailleEquipage) {
        super("Le vaisseau " + vaisseau.nom() + " (" + vaisseau.id() + ") accepte au plus "
                + (vaisseau.capacitePassagers() + 1) + " personnes, l'équipage en compte " + tailleEquipage);
    }
}
