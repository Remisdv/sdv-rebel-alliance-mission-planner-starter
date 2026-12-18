package com.supdevinci.rebelalliancemissionplanner.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.supdevinci.rebelalliancemissionplanner.dto.dtosEntrant.VaisseauApiDto;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

class VaisseauMapperTest {

    private static VaisseauApiDto dto(String nom, String crew, String passengers) {
        return new VaisseauApiDto(nom, crew, passengers, null);
    }

    @Test
    void additionneEquipageEtPassagers() {
        Vaisseau falcon = VaisseauMapper.toVaisseau(dto("Millennium Falcon", "4", "6"), 10).orElseThrow();

        assertThat(falcon.id()).isEqualTo(10);
        assertThat(falcon.capacitePassagers()).isEqualTo(10);
    }

    @Test
    void convertitLesFormatsParticuliers() {
        assertThat(VaisseauMapper.parserNombre("1,000")).isEqualTo(1000);
        assertThat(VaisseauMapper.parserNombre("30-165")).isEqualTo(165);
        assertThat(VaisseauMapper.parserNombre("unknown")).isZero();
        assertThat(VaisseauMapper.parserNombre("n/a")).isZero();
        assertThat(VaisseauMapper.parserNombre("0.5")).isZero();
        assertThat(VaisseauMapper.parserNombre("")).isZero();
        assertThat(VaisseauMapper.parserNombre(null)).isZero();
        assertThat(VaisseauMapper.parserNombre("99999999999")).isZero();
    }

    @Test
    void neDepassePasLaCapaciteMaximale() {
        Vaisseau geant = VaisseauMapper.toVaisseau(dto("Géant", "2147483647", "2147483647"), 1).orElseThrow();

        assertThat(geant.capacitePassagers()).isEqualTo(Integer.MAX_VALUE);
    }

    @Test
    void exclutLesVaisseauxSansNomSansDecalerLesIdentifiants() {
        List<VaisseauApiDto> dtos = Arrays.asList(
                dto("X-wing", "1", "0"),
                dto(null, "1", "0"),
                null,
                dto("  ", "1", "0"),
                dto("Y-wing", "unknown", "n/a"));

        List<Vaisseau> vaisseaux = VaisseauMapper.toVaisseaux(dtos);

        assertThat(vaisseaux).extracting(Vaisseau::id).containsExactly(1, 5);
        assertThat(vaisseaux).extracting(Vaisseau::nom).containsExactly("X-wing", "Y-wing");
        assertThat(vaisseaux.get(1).capacitePassagers()).isZero();
    }

    @Test
    void listeAbsenteDonneUnCatalogueVide() {
        assertThat(VaisseauMapper.toVaisseaux(null)).isEmpty();
    }
}
