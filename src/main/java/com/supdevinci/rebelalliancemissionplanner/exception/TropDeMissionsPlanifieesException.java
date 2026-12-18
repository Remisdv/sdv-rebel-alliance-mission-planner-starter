package com.supdevinci.rebelalliancemissionplanner.exception;

import lombok.Getter;

@Getter
public class TropDeMissionsPlanifieesException extends MissionPlannerException {

    private final int limite;

    public TropDeMissionsPlanifieesException(int limite) {
        super("On ne peut pas avoir plus de " + limite + " missions en cours en même temps : terminez-en une avant d'en créer une nouvelle");
        this.limite = limite;
    }
}
