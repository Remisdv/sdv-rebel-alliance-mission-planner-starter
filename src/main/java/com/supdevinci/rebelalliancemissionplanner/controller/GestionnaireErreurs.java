package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionPlannerException;
import com.supdevinci.rebelalliancemissionplanner.exception.TropDeMissionsPlanifieesException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauSansPiloteException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduit les exceptions métier en réponses HTTP (format ProblemDetail), à un seul endroit.
 * Le client ne reçoit que le message lisible, jamais la trace ni le nom de la classe.
 */
@RestControllerAdvice
public class GestionnaireErreurs {

    private static final Logger LOG = LoggerFactory.getLogger(GestionnaireErreurs.class);

    // 404 : mission, vaisseau, planète ou personnage inconnu
    @ExceptionHandler(ElementIntrouvableException.class)
    public ProblemDetail introuvable(ElementIntrouvableException e) {
        return probleme(HttpStatus.NOT_FOUND, "Ressource introuvable", e);
    }

    // 409 : la requête est correcte mais entre en conflit avec l'état actuel (R3, R5)
    @ExceptionHandler({VaisseauDejaEngageException.class, MissionDejaTermineeException.class})
    public ProblemDetail conflit(MissionPlannerException e) {
        return probleme(HttpStatus.CONFLICT, "Conflit avec l'état des missions", e);
    }

    // 409 : R6, on indique en plus à l'appelant le nombre de missions autorisées
    @ExceptionHandler(TropDeMissionsPlanifieesException.class)
    public ProblemDetail tropDeMissions(TropDeMissionsPlanifieesException e) {
        ProblemDetail probleme = probleme(HttpStatus.CONFLICT, "Trop de missions en cours", e);
        probleme.setProperty("limiteMissionsEnCours", e.getLimite());
        return probleme;
    }

    // 422 : la requête est bien formée mais son contenu viole une règle métier (R2, R4)
    @ExceptionHandler({EquipageTropNombreuxException.class, VaisseauSansPiloteException.class})
    public ProblemDetail regleNonRespectee(MissionPlannerException e) {
        return probleme(HttpStatus.UNPROCESSABLE_CONTENT, "Règle métier non respectée", e);
    }

    // 400 : mission invalide (nom vide, équipage absent)
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail requeteInvalide(IllegalArgumentException e) {
        return probleme(HttpStatus.BAD_REQUEST, "Requête invalide", e);
    }

    private ProblemDetail probleme(HttpStatus statut, String titre, RuntimeException e) {
        LOG.warn("Requête refusée ({}) : {}", statut.value(), e.getMessage());
        ProblemDetail probleme = ProblemDetail.forStatusAndDetail(statut, e.getMessage());
        probleme.setTitle(titre);
        return probleme;
    }
}
