package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDto;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Scénario lisible comme une histoire. Rejoué tel quel avec Spring dans ScenarioMissionSpringTest.
class ScenarioMissionTest {

    @Test
    void scenarioSansSpring() {
        jouer(new MissionServiceImpl(new MissionRepositoryInMemory(), new VaisseauRepositoryInMemory(),
                new PlaneteRepositoryInMemory(), new PersonnageRepositoryInMemory()));
    }

    static void jouer(MissionService etatMajor) {
        // Han, Chewie et Leia partent pour Yavin IV à bord du Millennium Falcon.
        MissionDto evacuation = creer(etatMajor, "Évacuation de Yavin", 3, 10, List.of(14, 13, 5));

        // Wedge veut emmener Biggs en X-wing : pas de place passager, refusé (R2).
        assertThatThrownBy(() -> creer(etatMajor, "Patrouille", 1, 12, List.of(18, 9)))
                .isInstanceOf(EquipageTropNombreuxException.class);

        // Luke décolle seul en X-wing vers Tatooine.
        MissionDto retour = creer(etatMajor, "Retour à Tatooine", 1, 12, List.of(1));

        // Lando réclame le Falcon, déjà parti pour Yavin : refusé (R3).
        assertThatThrownBy(() -> creer(etatMajor, "Bespin", 1, 10, List.of(25)))
                .isInstanceOf(VaisseauDejaEngageException.class);

        // Une planète absente du catalogue : refusé (R1).
        assertThatThrownBy(() -> creer(etatMajor, "Inconnue", 999, 17, List.of(31)))
                .isInstanceOf(ElementIntrouvableException.class);

        // L'état-major retrouve et liste les missions : seules les deux valides existent.
        assertThat(etatMajor.getMission(evacuation.id())).contains(evacuation);
        assertThat(etatMajor.getMissions()).containsExactly(evacuation, retour);

        // R5 : l'évacuation est terminée, le Falcon est libéré et Lando peut partir pour Bespin.
        etatMajor.terminerMission(evacuation.id());
        MissionDto bespin = creer(etatMajor, "Bespin", 1, 10, List.of(25));

        // Terminer deux fois la même mission est refusé.
        assertThatThrownBy(() -> etatMajor.terminerMission(evacuation.id()))
                .isInstanceOf(MissionDejaTermineeException.class);
        assertThat(etatMajor.getMissions()).containsExactly(evacuation, retour, bespin);
    }

    private static MissionDto creer(MissionService etatMajor, String nom, int idPlanete, int idVaisseau, List<Integer> equipage) {
        return etatMajor.createMissionService(new MissionDto(0, nom, idPlanete, idVaisseau, equipage));
    }
}
