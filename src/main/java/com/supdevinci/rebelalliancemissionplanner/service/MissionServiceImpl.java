package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionDto;
import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.TropDeMissionsPlanifieesException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauSansPiloteException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.StatutMission;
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
    public void toggleMission(int id) {
        missionRepository.toggleMissionStatut(id);
        LOG.info("Statut de la mission modifié avec succès : {}", id);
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

        // pas plus de 4 missions avec l'enum StatutMission.PLANIFIEE peut être
        // planifiées en même temps pour toutes les planettes
        if (missionRepository.getMissions().stream()
                .filter(m -> m.getStatut() != StatutMission.TERMINEE)
                .filter(m -> m.getId() != mission.getId())
                .count() >= 4) {
            throw new TropDeMissionsPlanifieesException("On ne peut pas planifiées plus de 4 missions en même temps");
        }

        if (mission.getEquipage().size() > vaisseau.capacitePassagers() + 1) {
            throw new EquipageTropNombreuxException(vaisseau, mission.getEquipage().size());
        }

        Optional<Mission> autreMission = missionRepository.getMissionByIdVaisseau(vaisseau.id())
                .filter(enCours -> enCours.getId() != mission.getId());
        if (autreMission.isPresent()) {
            throw new VaisseauDejaEngageException(vaisseau, autreMission.get());
        }

        if (!vaisseau.pilotes().isEmpty() && vaisseau.pilotes().stream().noneMatch(mission.getEquipage()::contains)) {
            throw new VaisseauSansPiloteException(vaisseau);
        }
    }
}
