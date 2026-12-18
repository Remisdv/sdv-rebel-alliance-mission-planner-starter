package com.supdevinci.rebelalliancemissionplanner.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests HTTP des missions. Les missions sont gardées en mémoire dans un bean partagé par tous les
// @SpringBootTest : chaque test repart d'un contexte neuf (@DirtiesContext) pour ne dépendre d'aucun autre.
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class MissionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void scenarioCatalogueCreationTerminaisonReengagement() throws Exception {
        // L'état-major consulte le catalogue.
        mockMvc.perform(get("/vaisseaux")).andExpect(status().isOk());
        mockMvc.perform(get("/planetes")).andExpect(status().isOk());
        mockMvc.perform(get("/personnages")).andExpect(status().isOk());

        // Han, Chewie et Leia partent pour Yavin IV à bord du Falcon : 201 + Location.
        mockMvc.perform(creer("Évacuation de Yavin", 3, 10, "14, 13, 5"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/missions/1")))
                .andExpect(jsonPath("$.statut").value("PLANIFIEE"));

        // La mission se consulte avec les noms.
        mockMvc.perform(get("/missions/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planete.nom").value("Yavin IV"))
                .andExpect(jsonPath("$.vaisseau.nom").value("Millennium Falcon"))
                .andExpect(jsonPath("$.equipage[0].nom").value("Han Solo"));

        // Lando réclame le Falcon, déjà engagé : 409 (R3).
        mockMvc.perform(creer("Bespin", 1, 10, "25"))
                .andExpect(status().isConflict());

        // L'évacuation est terminée.
        mockMvc.perform(post("/missions/1/terminer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statut").value("TERMINEE"));

        // Le Falcon est libéré : Lando peut partir.
        mockMvc.perform(creer("Bespin", 1, 10, "25"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/missions/2")));

        mockMvc.perform(get("/missions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void missionInconnueRenvoie404() throws Exception {
        mockMvc.perform(get("/missions/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(containsString("999")));
        mockMvc.perform(post("/missions/999/terminer"))
                .andExpect(status().isNotFound());
    }

    @Test
    void elementDuCatalogueInconnuRenvoie404() throws Exception {
        mockMvc.perform(creer("Inconnue", 999, 10, "14")).andExpect(status().isNotFound());
        mockMvc.perform(creer("Inconnu", 1, 999, "14")).andExpect(status().isNotFound());
        mockMvc.perform(creer("Inconnu", 1, 10, "14, 999")).andExpect(status().isNotFound());
    }

    @Test
    void missionDejaTermineeRenvoie409() throws Exception {
        mockMvc.perform(creer("Reco", 1, 10, "14")).andExpect(status().isCreated());
        mockMvc.perform(post("/missions/1/terminer")).andExpect(status().isOk());

        mockMvc.perform(post("/missions/1/terminer"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("déjà terminée")));
    }

    @Test
    void equipageTropNombreuxRenvoie422() throws Exception {
        // Wedge veut emmener Biggs en X-wing : pas de place passager.
        mockMvc.perform(creer("Patrouille", 1, 12, "18, 9"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value(containsString("X-wing")))
                // le client ne voit ni trace ni nom de classe
                .andExpect(jsonPath("$.detail").value(not(containsString("Exception"))))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void tropDeMissionsEnCoursRenvoie409AvecLaLimite() throws Exception {
        mockMvc.perform(creer("Un", 1, 10, "14")).andExpect(status().isCreated());
        mockMvc.perform(creer("Deux", 1, 12, "1")).andExpect(status().isCreated());
        mockMvc.perform(creer("Trois", 3, 17, "5")).andExpect(status().isCreated());
        mockMvc.perform(creer("Quatre", 3, 9, "13")).andExpect(status().isCreated());

        mockMvc.perform(creer("Cinq", 4, 17, "25"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.limiteMissionsEnCours").value(4));
    }

    @Test
    void missionSansNomRenvoie400() throws Exception {
        mockMvc.perform(creer(" ", 1, 10, "14"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void corpsIlisibleRenvoie400AuFormatProblemDetail() throws Exception {
        mockMvc.perform(post("/missions").contentType(MediaType.APPLICATION_JSON).content("{\"nom\": "))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
    }

    private static org.springframework.test.web.servlet.RequestBuilder creer(String nom, int idPlanete, int idVaisseau, String equipage) {
        return post("/missions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nom": "%s", "idPlanete": %d, "idVaisseau": %d, "equipage": [%s]}
                        """.formatted(nom, idPlanete, idVaisseau, equipage));
    }
}
