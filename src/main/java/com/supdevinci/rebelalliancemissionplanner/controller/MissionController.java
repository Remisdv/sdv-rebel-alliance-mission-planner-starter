package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionDto;
import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/missions")
public class MissionController {

    private final MissionService missionService;

    public MissionController(MissionService missionService) {
        this.missionService = missionService;
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<MissionDto> listMissions() {
        return missionService.getMissions();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MissionDto getMission(@PathVariable int id) {
        return missionService.getMission(id)
                .orElseThrow(() -> new ElementIntrouvableException("mission", id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MissionDto postMission(@RequestBody MissionDto missionDto) {
        return missionService.createMissionService(missionDto);
    }

    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MissionDto patchMission(@PathVariable int id, @RequestBody MissionDto missionDto) {
        return missionService.updateMissionService(id, missionDto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMission(@PathVariable int id) {
        missionService.deleteMissionService(id);
    }

    @PatchMapping("/{id}/statut")
    @ResponseStatus(HttpStatus.OK)
    public void patchStatutMission(@PathVariable int id) {
        missionService.toggleMission(id);
    }
}
