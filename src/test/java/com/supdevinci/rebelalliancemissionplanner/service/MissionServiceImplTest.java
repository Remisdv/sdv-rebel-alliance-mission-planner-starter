package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauSansPiloteException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MissionServiceImplTest {

    private static final int TATOOINE = 1, YAVIN = 3;
    private static final int FALCON = 10, XWING = 12;          // capacités : 6 et 0 passagers
    private static final int LUKE = 1, LEIA = 5, BIGGS = 9, CHEWIE = 13, HAN = 14, WEDGE = 18, PORKINS = 19, LANDO = 25;

    private MissionService service;

    @BeforeEach
    void setUp() {
        service = new MissionServiceImpl(new MissionRepositoryInMemory(), new VaisseauRepositoryInMemory(),
                new PlaneteRepositoryInMemory(), new PersonnageRepositoryInMemory());
    }

    @Test
    void uneMissionValideEstCreeeRetrouveeEtListee() {
        Mission creee = service.createMissionService("Sauvetage", TATOOINE, FALCON, List.of(HAN, LEIA));

        assertThat(creee.id()).isPositive();
        assertThat(service.getMission(creee.id())).contains(creee);
        assertThat(service.getMissions()).containsExactly(creee);
    }

    @Test
    void chaqueMissionRecoitSonPropreIdentifiant() {
        Mission a = service.createMissionService("A", TATOOINE, FALCON, List.of(HAN));
        Mission b = service.createMissionService("B", YAVIN, XWING, List.of(LUKE));

        assertThat(a.id()).isNotEqualTo(b.id());
    }

    // R1

    @Test
    void r1RefuseUnePlaneteInconnue() {
        assertThatThrownBy(() -> service.createMissionService("Reco", 999, FALCON, List.of(HAN)))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessageContaining("planète").hasMessageContaining("999");
    }

    @Test
    void r1RefuseUnVaisseauInconnu() {
        assertThatThrownBy(() -> service.createMissionService("Reco", TATOOINE, 999, List.of(HAN)))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessageContaining("vaisseau").hasMessageContaining("999");
    }

    @Test
    void r1RefuseUnMembreDEquipageInconnuMemeSIlNEstPasLePremier() {
        assertThatThrownBy(() -> service.createMissionService("Reco", TATOOINE, FALCON, List.of(HAN, 999)))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessageContaining("personnage").hasMessageContaining("999");
        assertThat(service.getMissions()).isEmpty();
    }

    // R2 : Falcon = 6 passagers + 1 pilote

    @Test
    void r2AccepteUnEquipageDeCapacitePlusUn() {
        List<Integer> sept = List.of(HAN, CHEWIE, LEIA, LUKE, LANDO, WEDGE, BIGGS);

        assertThat(service.createMissionService("Plein", TATOOINE, FALCON, sept).equipage()).hasSize(7);
    }

    @Test
    void r2RefuseUnEquipageDeCapacitePlusDeux() {
        List<Integer> huit = List.of(HAN, CHEWIE, LEIA, LUKE, LANDO, WEDGE, BIGGS, PORKINS);

        assertThatThrownBy(() -> service.createMissionService("Surcharge", TATOOINE, FALCON, huit))
                .isInstanceOf(EquipageTropNombreuxException.class)
                .hasMessageContaining("Millennium Falcon").hasMessageContaining("8");
        assertThat(service.getMissions()).isEmpty();
    }

    @Test
    void r2LeXWingNAccepteQueSonPilote() {
        service.createMissionService("Solo", TATOOINE, XWING, List.of(LUKE));

        assertThatThrownBy(() -> service.createMissionService("Duo", TATOOINE, XWING, List.of(WEDGE, BIGGS)))
                .isInstanceOf(EquipageTropNombreuxException.class);
    }

    // R3

    @Test
    void r3RefuseUnVaisseauDejaEngage() {
        Mission premiere = service.createMissionService("Première", TATOOINE, FALCON, List.of(HAN));

        assertThatThrownBy(() -> service.createMissionService("Seconde", YAVIN, FALCON, List.of(LANDO)))
                .isInstanceOf(VaisseauDejaEngageException.class)
                .hasMessageContaining("Millennium Falcon").hasMessageContaining(String.valueOf(premiere.id()));
        assertThat(service.getMissions()).containsExactly(premiere);
    }

    @Test
    void r3ModifierUneMissionNeLaBloquePasSurSonPropreVaisseau() {
        Mission mission = service.createMissionService("Avant", TATOOINE, FALCON, List.of(HAN));

        service.updateMissionService(mission.id(), "Après", YAVIN, FALCON, List.of(HAN, CHEWIE));

        assertThat(service.getMission(mission.id())).get().extracting(Mission::nom).isEqualTo("Après");
    }

    @Test
    void lesErreursMetierPartagentUnAncetreCommun() {
        assertThatThrownBy(() -> service.createMissionService("Reco", 999, FALCON, List.of(HAN)))
                .isInstanceOf(com.supdevinci.rebelalliancemissionplanner.exception.MissionPlannerException.class);
    }

    @Test
    void r4LaMissionNecontientPasDePilotePourLeVaisseau() {
        assertThatThrownBy(() -> service.createMissionService("Reco", TATOOINE, FALCON, List.of(LUKE)))
                .isInstanceOf(VaisseauSansPiloteException.class)
                .hasMessageContaining("Millennium Falcon").hasMessageContaining("13, 14, 25, 31");
    }
}
