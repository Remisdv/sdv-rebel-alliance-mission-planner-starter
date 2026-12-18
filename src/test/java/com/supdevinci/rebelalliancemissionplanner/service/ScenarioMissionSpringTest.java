package com.supdevinci.rebelalliancemissionplanner.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

// Câblage : cette fois Spring crée et relie les objets, le même scénario doit passer.
// Le scénario crée des missions : le contexte est jeté après la classe pour ne pas polluer les autres tests.
@SpringBootTest
@DirtiesContext
class ScenarioMissionSpringTest {

    @Autowired
    private MissionService missionService;

    @Test
    void scenarioAvecSpring() {
        ScenarioMissionTest.jouer(missionService);
    }
}
