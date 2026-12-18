package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionDetailDto;
import com.supdevinci.rebelalliancemissionplanner.dto.MissionDto;
import com.supdevinci.rebelalliancemissionplanner.dto.PersonnageDto;
import com.supdevinci.rebelalliancemissionplanner.dto.PlaneteDto;
import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauDto;
import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.TropDeMissionsPlanifieesException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauSansPiloteException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public class MissionServiceImpl implements MissionService {
    // R6 : l'alliance n'a les ressources que pour 4 missions en cours à la fois.
    public static final int LIMITE_MISSIONS_EN_COURS = 4;

    private final MissionRepository missionRepository;
    private final VaisseauRepository vaisseauRepository;
    private final PlaneteRepository planeteRepository;
    private final PersonnageRepository personnageRepository;
    private static final Logger LOG = LoggerFactory.getLogger(MissionServiceImpl.class);

    public MissionServiceImpl(MissionRepository missionRepository, VaisseauRepository vaisseauRepository,
            PlaneteRepository planeteRepository, PersonnageRepository personnageRepository) {
        this.missionRepository = missionRepository;
        this.vaisseauRepository = vaisseauRepository;
        this.personnageRepository = personnageRepository;
        this.planeteRepository = planeteRepository;
    }

    @Override
    public List<MissionDto> getMissions() {
        return missionRepository.getMissions().stream()
                .map(MissionDto::from)
                .toList();
    }

    @Override
    public Optional<MissionDto> getMission(int id) {
        return missionRepository.getMissionById(id).map(MissionDto::from);
    }

    @Override
    public List<MissionDetailDto> getMissionsDetail() {
        return missionRepository.getMissions().stream()
                .map(this::detailler)
                .toList();
    }

    @Override
    public Optional<MissionDetailDto> getMissionDetail(int id) {
        return missionRepository.getMissionById(id).map(this::detailler);
    }

    @Override
    public MissionDto createMissionService(MissionDto missionDto) {
        Mission mission = new Mission(0, missionDto.nom(), missionDto.idPlanete(), missionDto.idVaisseau(),
                missionDto.equipage());
        verifierRegles(mission);
        return MissionDto.from(missionRepository.createMission(mission));
    }

    @Override
    public MissionDto updateMissionService(int id, MissionDto missionDto) {
        Mission missionAModifier = missionRepository.getMissionById(id)
                .orElseThrow(() -> new ElementIntrouvableException("Mission", id));
        Mission missionModifiee = new Mission(id, missionDto.nom(), missionDto.idPlanete(), missionDto.idVaisseau(),
                missionDto.equipage());
        missionModifiee.setStatut(missionAModifier.getStatut());
        verifierRegles(missionModifiee);
        missionRepository.updateMission(missionModifiee);
        LOG.info("Mission modifiée avec succès : {}", missionModifiee);
        return MissionDto.from(missionModifiee);
    }

    @Override
    public void deleteMissionService(int id) {
        missionRepository.deleteMission(id);
        LOG.info("Mission supprimée avec succès : {}", id);
    }

    @Override
    public MissionDetailDto terminerMission(int id) {
        Mission mission = missionRepository.getMissionById(id)
                .orElseThrow(() -> new ElementIntrouvableException("mission", id));
        mission.terminer();
        missionRepository.updateMission(mission);
        LOG.info("Mission terminée, vaisseau {} libéré : {}", mission.getIdVaisseau(), id);
        return detailler(mission);
    }

    private void verifierRegles(Mission mission) {
        planeteRepository.findById(mission.getIdPlanete())
                .orElseThrow(() -> new ElementIntrouvableException("planète", mission.getIdPlanete()));
        Vaisseau vaisseau = vaisseauRepository.findById(mission.getIdVaisseau())
                .orElseThrow(() -> new ElementIntrouvableException("vaisseau", mission.getIdVaisseau()));
        for (int idPersonnage : mission.getEquipage()) {
            personnageRepository.findById(idPersonnage)
                    .orElseThrow(() -> new ElementIntrouvableException("personnage", idPersonnage));
        }

        // R6 : pas plus de LIMITE_MISSIONS_EN_COURS missions non terminées, toutes planètes confondues
        if (missionRepository.getMissions().stream()
                .filter(Mission::estEnCours)
                .filter(m -> m.getId() != mission.getId())
                .count() >= LIMITE_MISSIONS_EN_COURS) {
            throw new TropDeMissionsPlanifieesException(LIMITE_MISSIONS_EN_COURS);
        }

        if (mission.getEquipage().size() > vaisseau.capacitePassagers() + 1) {
            throw new EquipageTropNombreuxException(vaisseau, mission.getEquipage().size());
        }

        // R3 (avec R5) : seules les missions non terminées engagent le vaisseau
        Optional<Mission> autreMission = missionRepository.getMissions().stream()
                .filter(Mission::estEnCours)
                .filter(enCours -> enCours.getIdVaisseau() == vaisseau.id())
                .filter(enCours -> enCours.getId() != mission.getId())
                .findFirst();
        if (autreMission.isPresent()) {
            throw new VaisseauDejaEngageException(vaisseau, autreMission.get());
        }

        if (!vaisseau.pilotes().isEmpty() && vaisseau.pilotes().stream().noneMatch(mission.getEquipage()::contains)) {
            throw new VaisseauSansPiloteException(vaisseau);
        }
    }

    private MissionDetailDto detailler(Mission mission) {
        PlaneteDto planete = planeteRepository.findById(mission.getIdPlanete())
                .map(PlaneteDto::from)
                .orElseThrow(() -> new ElementIntrouvableException("planète", mission.getIdPlanete()));
        VaisseauDto vaisseau = vaisseauRepository.findById(mission.getIdVaisseau())
                .map(VaisseauDto::from)
                .orElseThrow(() -> new ElementIntrouvableException("vaisseau", mission.getIdVaisseau()));
        List<PersonnageDto> equipage = mission.getEquipage().stream()
                .map(idPersonnage -> personnageRepository.findById(idPersonnage)
                        .map(PersonnageDto::from)
                        .orElseThrow(() -> new ElementIntrouvableException("personnage", idPersonnage)))
                .toList();
        return new MissionDetailDto(mission.getId(), mission.getNom(), mission.getStatut().name(), planete, vaisseau, equipage);
    }
}
