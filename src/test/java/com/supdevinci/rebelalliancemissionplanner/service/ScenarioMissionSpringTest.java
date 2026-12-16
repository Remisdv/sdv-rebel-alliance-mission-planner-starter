package com.supdevinci.rebelalliancemissionplanner.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

// Câblage : cette fois Spring crée et relie les objets, le même scénario doit passer.
@SpringBootTest
class ScenarioMissionSpringTest {

    @Autowired
    private MissionService missionService;

    @Test
    void scenarioAvecSpring() {
        ScenarioMissionTest.jouer(missionService);
    }
}
