package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionDetailDto;
import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDto;
import com.supdevinci.rebelalliancemissionplanner.dto.PlaneteDto;
import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauDto;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MissionController.class)
public class MissionControllerMvc {

    @Autowired
    private MockMvc mockMvc;


    @MockitoBean
    MissionService missionService;

    @Test
    void listeLesMissionsAvecLesNoms() throws Exception {
        MissionDetailDto mission = new MissionDetailDto(1, "Mission 1", "PLANIFIEE",
                new PlaneteDto(1, "Tatooine"),
                new VaisseauDto(10, "Millennium Falcon", 6, List.of(13, 14, 25, 31)),
                List.of(new PersonnageDto(14, "Han Solo")));
        when(missionService.getMissionsDetail()).thenReturn(List.of(mission));

        mockMvc.perform(get("/missions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].nom").value("Mission 1"))
                .andExpect(jsonPath("$[0].planete.nom").value("Tatooine"))
                .andExpect(jsonPath("$[0].vaisseau.nom").value("Millennium Falcon"))
                .andExpect(jsonPath("$[0].equipage[0].nom").value("Han Solo"));
    }
}
