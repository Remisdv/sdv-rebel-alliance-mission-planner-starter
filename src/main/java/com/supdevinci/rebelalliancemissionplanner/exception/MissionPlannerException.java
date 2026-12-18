package com.supdevinci.rebelalliancemissionplanner.exception;

public abstract class MissionPlannerException extends RuntimeException {

    protected MissionPlannerException(String message) {
        super(message);
    }

    protected MissionPlannerException(String message, Throwable cause) {
        super(message, cause);
    }
}
