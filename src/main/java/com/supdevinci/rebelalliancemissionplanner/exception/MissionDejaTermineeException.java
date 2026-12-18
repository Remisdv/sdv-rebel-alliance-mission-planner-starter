package com.supdevinci.rebelalliancemissionplanner.exception;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;

public class MissionDejaTermineeException extends MissionPlannerException {

    public MissionDejaTermineeException(Mission mission) {
        super("La mission " + mission.getId() + " « " + mission.getNom() + " » est déjà terminée");
    }
}
