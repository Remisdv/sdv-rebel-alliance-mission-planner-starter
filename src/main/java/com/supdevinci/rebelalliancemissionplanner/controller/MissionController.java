package com.supdevinci.rebelalliancemissionplanner.controller;

import java.util.List;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;

import org.springframework.web.bind.annotation.DeleteMapping;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;

@Controller
public class MissionController {
    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    @GetMapping("/missions")
    public List<Mission> listMissions() {

        return missionService.getMissions();
    }

    @GetMapping("/missions/{id}")
    public String getMission(Model model) {
        return "mission";
    }

    @PostMapping("/missions")
    public String postMethodName(@RequestBody String entity) {
        // TODO: process POST request

        return entity;
    }

    @PatchMapping("/missions/{id}")
    public String patchMission(@RequestBody String entity) {
        // TODO: process PATCH request

        return entity;
    }

    @DeleteMapping("/missions/{id}")
    public String deleteMission(@RequestBody String entity) {
        // TODO: process DELETE request

        return entity;
    }

}
