package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.PlaneteDto;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepositoryInMemory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PlaneteServiceImplTest {

    private PlaneteService service;

    @BeforeEach
    void setUp() {
        service = new PlaneteServiceImpl(new PlaneteRepositoryInMemory());
    }

    @Test
    void listeToutesLesPlanetesDuCatalogue() {
        assertThat(service.getPlanetes())
                .extracting(PlaneteDto::nom)
                .containsExactlyInAnyOrder("Tatooine", "Alderaan", "Yavin IV", "Hoth");
    }

    @Test
    void retrouveUnePlaneteParSonId() {
        assertThat(service.getPlanete(4)).contains(new PlaneteDto(4, "Hoth"));
    }

    @Test
    void renvoieVideSiLaPlaneteEstInconnue() {
        assertThat(service.getPlanete(999)).isEmpty();
    }
}
