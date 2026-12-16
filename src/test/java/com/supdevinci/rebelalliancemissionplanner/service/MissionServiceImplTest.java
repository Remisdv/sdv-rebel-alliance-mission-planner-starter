package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MissionServiceImplTest {

    private static final Planete TATOOINE = new Planete(1, "Tatooine");
    private static final Vaisseau FALCON = new Vaisseau(10, "Millennium Falcon", 6, false);
    private static final Vaisseau XWING = new Vaisseau(12, "X-wing", 0, false);
    private static final Personnage LUKE = new Personnage(1, "Luke Skywalker");
    private static final Personnage LEIA = new Personnage(5, "Leia Organa");

    private MissionRepository missionRepository;
    private MissionServiceImpl service;

    @BeforeEach
    void setUp() {
        missionRepository = mock(MissionRepository.class);
        when(missionRepository.getMissionByIdVaisseau(anyInt())).thenReturn(Optional.empty());
        service = new MissionServiceImpl(missionRepository, new VaisseauRepositoryInMemory(),
                new PlaneteRepositoryInMemory(), new PersonnageRepositoryInMemory());
    }

    @Test
    void creerUneMissionValideLEnregistre() {
        service.createMissionService(1, "Sauvetage", TATOOINE, FALCON, List.of(LUKE, LEIA));

        ArgumentCaptor<Mission> captee = ArgumentCaptor.forClass(Mission.class);
        verify(missionRepository).createMission(captee.capture());
        assertThat(captee.getValue().idPlanete()).isEqualTo(1);
        assertThat(captee.getValue().idVaisseau()).isEqualTo(10);
        assertThat(captee.getValue().equipage()).containsExactly(1, 5);
    }

    @Test
    void unPiloteSeulTientDansUnVaisseauSansPassager() {
        service.createMissionService(1, "Reco", TATOOINE, XWING, List.of(LUKE));

        verify(missionRepository).createMission(any());
    }

    @Test
    void refuseUnEquipageTropGrandPourLeVaisseau() {
        assertThatThrownBy(() -> service.createMissionService(1, "Reco", TATOOINE, XWING, List.of(LUKE, LEIA)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("pas assez de place");
        verify(missionRepository, never()).createMission(any());
    }

    @Test
    void refuseUnVaisseauInconnu() {
        Vaisseau inconnu = new Vaisseau(999, "Fantôme", 10, false);

        assertThatThrownBy(() -> service.createMissionService(1, "Reco", TATOOINE, inconnu, List.of(LUKE)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("n'existe pas");
        verify(missionRepository, never()).createMission(any());
    }

    @Test
    void refuseUnVaisseauDejaEnMission() {
        when(missionRepository.getMissionByIdVaisseau(10))
                .thenReturn(Optional.of(new Mission(7, "Autre", 1, 10, List.of(1))));

        assertThatThrownBy(() -> service.createMissionService(1, "Reco", TATOOINE, FALCON, List.of(LUKE)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("déjà en mission");
        verify(missionRepository, never()).createMission(any());
    }

    @Test
    void refuseUnePlaneteInconnue() {
        Planete inconnue = new Planete(999, "Nulle part");

        assertThatThrownBy(() -> service.createMissionService(1, "Reco", inconnue, FALCON, List.of(LUKE)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("planète");
        verify(missionRepository, never()).createMission(any());
    }

    @Test
    void refuseUnPersonnageInconnu() {
        Personnage inconnu = new Personnage(999, "Inconnu");

        assertThatThrownBy(() -> service.createMissionService(1, "Reco", TATOOINE, FALCON, List.of(inconnu)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("personnage");
        verify(missionRepository, never()).createMission(any());
    }

    @Test
    void uneMissionSansNomEstRefusee() {
        assertThatThrownBy(() -> new Mission(1, null, 1, 10, List.of(1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
