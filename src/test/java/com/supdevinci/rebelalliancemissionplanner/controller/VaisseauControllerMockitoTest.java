package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauDto;
import com.supdevinci.rebelalliancemissionplanner.service.VaisseauService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Teste le contrôleur seul : le service est remplacé par un mock Mockito.
@WebMvcTest(VaisseauController.class)
class VaisseauControllerMockitoTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VaisseauService vaisseauService;

    @Test
    void getVaisseauxRenvoieCeQueDonneLeService() throws Exception {
        when(vaisseauService.getVaisseaux()).thenReturn(List.of(
                new VaisseauDto(1, "X-Wing", 1, List.of(1))));

        mockMvc.perform(get("/vaisseaux"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nom").value("X-Wing"));

        verify(vaisseauService).getVaisseaux();
    }

    @Test
    void getVaisseauInconnuDuServiceRenvoie404() throws Exception {
        when(vaisseauService.getVaisseau(42)).thenReturn(Optional.empty());

        mockMvc.perform(get("/vaisseaux/42"))
                .andExpect(status().isNotFound());

        verify(vaisseauService).getVaisseau(42);
    }
}
