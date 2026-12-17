package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionPlannerException;
import com.supdevinci.rebelalliancemissionplanner.exception.TropDeMissionsPlanifieesException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduit les exceptions métier en réponses HTTP.
 */
@RestControllerAdvice
public class GestionnaireErreurs {

    @ExceptionHandler(ElementIntrouvableException.class)
    public ProblemDetail introuvable(ElementIntrouvableException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({VaisseauDejaEngageException.class, TropDeMissionsPlanifieesException.class})
    public ProblemDetail conflit(MissionPlannerException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler({MissionPlannerException.class, IllegalArgumentException.class})
    public ProblemDetail regleNonRespectee(RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }
}
