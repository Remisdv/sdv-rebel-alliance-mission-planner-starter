package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauDto;
import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.service.VaisseauService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/vaisseaux")
public class VaisseauController {

    private final VaisseauService vaisseauService;

    public VaisseauController(VaisseauService vaisseauService) {
        this.vaisseauService = vaisseauService;
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<VaisseauDto> listVaisseaux() {
        return vaisseauService.getVaisseaux();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public VaisseauDto getVaisseau(@PathVariable int id) {
        return vaisseauService.getVaisseau(id)
                .orElseThrow(() -> new ElementIntrouvableException("vaisseau", id));
    }
}
