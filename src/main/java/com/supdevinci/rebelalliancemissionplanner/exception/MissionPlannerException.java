package com.supdevinci.rebelalliancemissionplanner.exception;

// Ancêtre commun des erreurs métier : au jour 2, chaque sous-classe aura son propre code HTTP.
public abstract class MissionPlannerException extends RuntimeException {

    protected MissionPlannerException(String message) {
        super(message);
    }
}
