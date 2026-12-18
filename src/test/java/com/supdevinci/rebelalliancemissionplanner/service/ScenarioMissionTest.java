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

class ScenarioMissionTest {

    @Test
    void scenarioSansSpring() {
        jouer(new MissionServiceImpl(new MissionRepositoryInMemory(), new VaisseauRepositoryInMemory(),
                new PlaneteRepositoryInMemory(), new PersonnageRepositoryInMemory()));
    }

    static void jouer(MissionService etatMajor) {
        MissionDto evacuation = creer(etatMajor, "Évacuation de Yavin", 3, 10, List.of(14, 13, 5));

        assertThatThrownBy(() -> creer(etatMajor, "Patrouille", 1, 12, List.of(18, 9)))
                .isInstanceOf(EquipageTropNombreuxException.class);

        MissionDto retour = creer(etatMajor, "Retour à Tatooine", 1, 12, List.of(1));

        assertThatThrownBy(() -> creer(etatMajor, "Bespin", 1, 10, List.of(25)))
                .isInstanceOf(VaisseauDejaEngageException.class);

        assertThatThrownBy(() -> creer(etatMajor, "Inconnue", 999, 17, List.of(31)))
                .isInstanceOf(ElementIntrouvableException.class);

        assertThat(etatMajor.getMission(evacuation.id())).contains(evacuation);
        assertThat(etatMajor.getMissions()).containsExactly(evacuation, retour);

        etatMajor.terminerMission(evacuation.id());
        MissionDto bespin = creer(etatMajor, "Bespin", 1, 10, List.of(25));

        assertThatThrownBy(() -> etatMajor.terminerMission(evacuation.id()))
                .isInstanceOf(MissionDejaTermineeException.class);
        assertThat(etatMajor.getMissions()).containsExactly(evacuation, retour, bespin);
    }

    private static MissionDto creer(MissionService etatMajor, String nom, int idPlanete, int idVaisseau, List<Integer> equipage) {
        return etatMajor.createMissionService(new MissionDto(0, nom, idPlanete, idVaisseau, equipage));
    }
}
