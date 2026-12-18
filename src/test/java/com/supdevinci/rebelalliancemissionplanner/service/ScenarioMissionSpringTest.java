package com.supdevinci.rebelalliancemissionplanner.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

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
