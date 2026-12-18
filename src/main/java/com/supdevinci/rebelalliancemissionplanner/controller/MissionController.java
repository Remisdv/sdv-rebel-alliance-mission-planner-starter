package com.supdevinci.rebelalliancemissionplanner.controller;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionDetailDto;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDto;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionRequeteDto;
import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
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
    public List<MissionDetailDto> listMissions() {
        return missionService.getMissionsDetail();
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MissionDetailDto getMission(@PathVariable int id) {
        return trouver(id);
    }

    @PostMapping
    public ResponseEntity<MissionDetailDto> postMission(@RequestBody MissionRequeteDto requete) {
        MissionDto creee = missionService.createMissionService(requete.toMissionDto(0));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creee.id())
                .toUri();
        return ResponseEntity.created(location).body(trouver(creee.id()));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public MissionDetailDto putMission(@PathVariable int id, @RequestBody MissionRequeteDto requete) {
        missionService.updateMissionService(id, requete.toMissionDto(id));
        return trouver(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMission(@PathVariable int id) {
        missionService.deleteMissionService(id);
    }

    // R5 : terminer est une action, le client ne modifie pas le statut lui-même.
    @PostMapping("/{id}/terminer")
    @ResponseStatus(HttpStatus.OK)
    public MissionDetailDto terminerMission(@PathVariable int id) {
        return missionService.terminerMission(id);
    }

    private MissionDetailDto trouver(int id) {
        return missionService.getMissionDetail(id)
                .orElseThrow(() -> new ElementIntrouvableException("mission", id));
    }
}
