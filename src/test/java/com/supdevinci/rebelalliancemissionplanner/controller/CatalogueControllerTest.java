package com.supdevinci.rebelalliancemissionplanner.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests HTTP des endpoints du catalogue (vaisseaux, planètes, personnages).
@SpringBootTest
@AutoConfigureMockMvc
class CatalogueControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Vaisseaux

    @Test
    void getVaisseauxRenvoieLeCatalogue() throws Exception {
        mockMvc.perform(get("/vaisseaux"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void getVaisseauParIdRenvoieLeVaisseau() throws Exception {
        mockMvc.perform(get("/vaisseaux/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Millennium Falcon"))
                .andExpect(jsonPath("$.capacitePassagers").value(6));
    }

    @Test
    void getVaisseauInconnuRenvoie404() throws Exception {
        mockMvc.perform(get("/vaisseaux/999"))
                .andExpect(status().isNotFound());
    }

    // Planètes

    @Test
    void getPlanetesRenvoieLeCatalogue() throws Exception {
        mockMvc.perform(get("/planetes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }

    @Test
    void getPlaneteParIdRenvoieLaPlanete() throws Exception {
        mockMvc.perform(get("/planetes/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Tatooine"));
    }

    @Test
    void getPlaneteInconnueRenvoie404() throws Exception {
        mockMvc.perform(get("/planetes/999"))
                .andExpect(status().isNotFound());
    }

    // Personnages

    @Test
    void getPersonnagesRenvoieLeCatalogue() throws Exception {
        mockMvc.perform(get("/personnages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(9));
    }

    @Test
    void getPersonnageParIdRenvoieLePersonnage() throws Exception {
        mockMvc.perform(get("/personnages/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Luke Skywalker"));
    }

    @Test
    void getPersonnageInconnuRenvoie404() throws Exception {
        mockMvc.perform(get("/personnages/999"))
                .andExpect(status().isNotFound());
    }
}
