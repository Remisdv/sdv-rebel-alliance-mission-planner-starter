package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.MissionDejaTermineeException;
import com.supdevinci.rebelalliancemissionplanner.exception.TropDeMissionsPlanifieesException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauSansPiloteException;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDto;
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
    private static final int TRANSPORT = 17, ETOILE_NOIRE = 9; // sans pilote attitré
    private static final int LUKE = 1, LEIA = 5, BIGGS = 9, CHEWIE = 13, HAN = 14, WEDGE = 18, PORKINS = 19, LANDO = 25;

    private MissionService service;

    @BeforeEach
    void setUp() {
        service = new MissionServiceImpl(new MissionRepositoryInMemory(), new VaisseauRepositoryInMemory(),
                new PlaneteRepositoryInMemory(), new PersonnageRepositoryInMemory());
    }

    @Test
    void uneMissionValideEstCreeeRetrouveeEtListee() {
        MissionDto creee = creer("Sauvetage", TATOOINE, FALCON, List.of(HAN, LEIA));

        assertThat(creee.id()).isPositive();
        assertThat(service.getMission(creee.id())).contains(creee);
        assertThat(service.getMissions()).containsExactly(creee);
    }

    @Test
    void chaqueMissionRecoitSonPropreIdentifiant() {
        MissionDto a = creer("A", TATOOINE, FALCON, List.of(HAN));
        MissionDto b = creer("B", YAVIN, XWING, List.of(LUKE));

        assertThat(a.id()).isNotEqualTo(b.id());
    }

    // R1

    @Test
    void r1RefuseUnePlaneteInconnue() {
        assertThatThrownBy(() -> creer("Reco", 999, FALCON, List.of(HAN)))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessageContaining("planète").hasMessageContaining("999");
    }

    @Test
    void r1RefuseUnVaisseauInconnu() {
        assertThatThrownBy(() -> creer("Reco", TATOOINE, 999, List.of(HAN)))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessageContaining("vaisseau").hasMessageContaining("999");
    }

    @Test
    void r1RefuseUnMembreDEquipageInconnuMemeSIlNEstPasLePremier() {
        assertThatThrownBy(() -> creer("Reco", TATOOINE, FALCON, List.of(HAN, 999)))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessageContaining("personnage").hasMessageContaining("999");
        assertThat(service.getMissions()).isEmpty();
    }

    // R2 : Falcon = 6 passagers + 1 pilote

    @Test
    void r2AccepteUnEquipageDeCapacitePlusUn() {
        List<Integer> sept = List.of(HAN, CHEWIE, LEIA, LUKE, LANDO, WEDGE, BIGGS);

        assertThat(creer("Plein", TATOOINE, FALCON, sept).equipage()).hasSize(7);
    }

    @Test
    void r2RefuseUnEquipageDeCapacitePlusDeux() {
        List<Integer> huit = List.of(HAN, CHEWIE, LEIA, LUKE, LANDO, WEDGE, BIGGS, PORKINS);

        assertThatThrownBy(() -> creer("Surcharge", TATOOINE, FALCON, huit))
                .isInstanceOf(EquipageTropNombreuxException.class)
                .hasMessageContaining("Millennium Falcon").hasMessageContaining("8");
        assertThat(service.getMissions()).isEmpty();
    }

    @Test
    void r2LeXWingNAccepteQueSonPilote() {
        creer("Solo", TATOOINE, XWING, List.of(LUKE));

        assertThatThrownBy(() -> creer("Duo", TATOOINE, XWING, List.of(WEDGE, BIGGS)))
                .isInstanceOf(EquipageTropNombreuxException.class);
    }

    // R3

    @Test
    void r3RefuseUnVaisseauDejaEngage() {
        MissionDto premiere = creer("Première", TATOOINE, FALCON, List.of(HAN));

        assertThatThrownBy(() -> creer("Seconde", YAVIN, FALCON, List.of(LANDO)))
                .isInstanceOf(VaisseauDejaEngageException.class)
                .hasMessageContaining("Millennium Falcon").hasMessageContaining(String.valueOf(premiere.id()));
        assertThat(service.getMissions()).containsExactly(premiere);
    }

    @Test
    void r3ModifierUneMissionNeLaBloquePasSurSonPropreVaisseau() {
        MissionDto mission = creer("Avant", TATOOINE, FALCON, List.of(HAN));

        service.updateMissionService(mission.id(), new MissionDto(0, "Après", YAVIN, FALCON, List.of(HAN, CHEWIE)));

        assertThat(service.getMission(mission.id())).get().extracting(MissionDto::nom).isEqualTo("Après");
    }

    @Test
    void lesErreursMetierPartagentUnAncetreCommun() {
        assertThatThrownBy(() -> creer("Reco", 999, FALCON, List.of(HAN)))
                .isInstanceOf(com.supdevinci.rebelalliancemissionplanner.exception.MissionPlannerException.class);
    }

    @Test
    void r4LaMissionNecontientPasDePilotePourLeVaisseau() {
        assertThatThrownBy(() -> creer("Reco", TATOOINE, FALCON, List.of(LUKE)))
                .isInstanceOf(VaisseauSansPiloteException.class)
                .hasMessageContaining("Millennium Falcon").hasMessageContaining("13, 14, 25, 31");
    }

    // R5

    @Test
    void r5UneMissionCreeeEstPlanifieeEtPeutEtreTerminee() {
        MissionDto mission = creer("Reco", TATOOINE, FALCON, List.of(HAN));

        assertThat(service.getMissionDetail(mission.id())).get().extracting("statut").isEqualTo("PLANIFIEE");
        assertThat(service.terminerMission(mission.id()).statut()).isEqualTo("TERMINEE");
    }

    @Test
    void r5UneMissionTermineeNePeutPasLEtreUneSecondeFois() {
        MissionDto mission = creer("Reco", TATOOINE, FALCON, List.of(HAN));
        service.terminerMission(mission.id());

        assertThatThrownBy(() -> service.terminerMission(mission.id()))
                .isInstanceOf(MissionDejaTermineeException.class)
                .hasMessageContaining(String.valueOf(mission.id()));
    }

    @Test
    void r5TerminerUneMissionInconnueEstRefuse() {
        assertThatThrownBy(() -> service.terminerMission(999))
                .isInstanceOf(ElementIntrouvableException.class)
                .hasMessageContaining("mission").hasMessageContaining("999");
    }

    @Test
    void r3r5UneMissionTermineeLibereSonVaisseau() {
        MissionDto premiere = creer("Première", TATOOINE, FALCON, List.of(HAN));
        service.terminerMission(premiere.id());

        MissionDto seconde = creer("Seconde", YAVIN, FALCON, List.of(LANDO));

        assertThat(seconde.idVaisseau()).isEqualTo(FALCON);
    }

    @Test
    void leDetailDUneMissionDonneLesNoms() {
        MissionDto mission = creer("Sauvetage", YAVIN, FALCON, List.of(HAN, LEIA));

        assertThat(service.getMissionDetail(mission.id())).get().satisfies(detail -> {
            assertThat(detail.planete().nom()).isEqualTo("Yavin IV");
            assertThat(detail.vaisseau().nom()).isEqualTo("Millennium Falcon");
            assertThat(detail.equipage()).extracting("nom").containsExactly("Han Solo", "Leia Organa");
        });
    }

    // R6

    @Test
    void r6RefuseUneCinquiemeMissionEnCoursEtIndiqueLaLimite() {
        remplirLesQuatreVaisseaux();

        assertThatThrownBy(() -> creer("Cinquième", TATOOINE, FALCON, List.of(LANDO)))
                .isInstanceOf(TropDeMissionsPlanifieesException.class)
                .hasMessageContaining("4")
                .extracting("limite").isEqualTo(MissionServiceImpl.LIMITE_MISSIONS_EN_COURS);
    }

    @Test
    void r6UneMissionTermineeNeCompteplusDansLaLimite() {
        MissionDto falcon = remplirLesQuatreVaisseaux();
        service.terminerMission(falcon.id());

        assertThat(creer("Cinquième", TATOOINE, FALCON, List.of(LANDO)).id()).isPositive();
    }

    private MissionDto remplirLesQuatreVaisseaux() {
        MissionDto falcon = creer("Un", TATOOINE, FALCON, List.of(HAN));
        creer("Deux", TATOOINE, XWING, List.of(LUKE));
        creer("Trois", YAVIN, TRANSPORT, List.of(LEIA));
        creer("Quatre", YAVIN, ETOILE_NOIRE, List.of(CHEWIE));
        return falcon;
    }

    private MissionDto creer(String nom, int idPlanete, int idVaisseau, List<Integer> equipage) {
        return service.createMissionService(new MissionDto(0, nom, idPlanete, idVaisseau, equipage));
    }
}
