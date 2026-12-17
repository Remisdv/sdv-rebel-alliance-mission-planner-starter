package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDto;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepositoryInMemory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PersonnageServiceImplTest {

    private PersonnageService service;

    @BeforeEach
    void setUp() {
        service = new PersonnageServiceImpl(new PersonnageRepositoryInMemory());
    }

    @Test
    void listeTousLesPersonnagesDuCatalogue() {
        assertThat(service.getPersonnages())
                .hasSize(9)
                .extracting(PersonnageDto::nom)
                .contains("Luke Skywalker", "Han Solo", "Chewbacca");
    }

    @Test
    void retrouveUnPersonnageParSonId() {
        assertThat(service.getPersonnage(14)).contains(new PersonnageDto(14, "Han Solo"));
    }

    @Test
    void renvoieVideSiLePersonnageEstInconnu() {
        assertThat(service.getPersonnage(999)).isEmpty();
    }
}
