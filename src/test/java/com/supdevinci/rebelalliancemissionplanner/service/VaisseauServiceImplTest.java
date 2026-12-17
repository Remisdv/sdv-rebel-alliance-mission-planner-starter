package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauDto;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepositoryInMemory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class VaisseauServiceImplTest {

    private VaisseauService service;

    @BeforeEach
    void setUp() {
        service = new VaisseauServiceImpl(new VaisseauRepositoryInMemory());
    }

    @Test
    void listeTousLesVaisseauxDuCatalogue() {
        assertThat(service.getVaisseaux())
                .extracting(VaisseauDto::nom)
                .containsExactlyInAnyOrder("Millennium Falcon", "X-wing", "Rebel transport", "Death Star");
    }

    @Test
    void retrouveUnVaisseauParSonId() {
        assertThat(service.getVaisseau(10))
                .hasValueSatisfying(v -> {
                    assertThat(v.nom()).isEqualTo("Millennium Falcon");
                    assertThat(v.capacitePassagers()).isEqualTo(6);
                });
    }

    @Test
    void renvoieVideSiLeVaisseauEstInconnu() {
        assertThat(service.getVaisseau(999)).isEmpty();
    }
}
