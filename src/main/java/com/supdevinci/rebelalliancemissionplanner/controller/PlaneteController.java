package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.PlaneteDto;
import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.service.PlaneteService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/planetes")
public class PlaneteController {

    private final PlaneteService planeteService;

    public PlaneteController(PlaneteService planeteService) {
        this.planeteService = planeteService;
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<PlaneteDto> listPlanetes() {
        return planeteService.getPlanetes();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public PlaneteDto getPlanete(@PathVariable int id) {
        return planeteService.getPlanete(id)
                .orElseThrow(() -> new ElementIntrouvableException("planète", id));
    }
}
