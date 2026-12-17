package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.MissionDto;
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

import java.util.List;
import java.util.Optional;

public class MissionServiceImpl implements MissionService {
    private final MissionRepository missionRepository;
    private final VaisseauRepository vaisseauRepository;
    private final PlaneteRepository planeteRepository;
    private final PersonnageRepository personnageRepository;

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
        Mission missionModifiee = new Mission(id, missionDto.nom(), missionDto.idPlanete(), missionDto.idVaisseau(),
                missionDto.equipage());
        verifierRegles(missionModifiee);
        missionRepository.updateMission(missionModifiee);
        return MissionDto.from(missionModifiee);
    }

    @Override
    public void deleteMissionService(int id) {
        missionRepository.deleteMission(id);
    }

    private void verifierRegles(Mission mission) {

        planeteRepository.findById(mission.idPlanete())
                .orElseThrow(() -> new ElementIntrouvableException("planète", mission.idPlanete()));
        Vaisseau vaisseau = vaisseauRepository.findById(mission.idVaisseau())
                .orElseThrow(() -> new ElementIntrouvableException("vaisseau", mission.idVaisseau()));
        for (int idPersonnage : mission.equipage()) {
            personnageRepository.findById(idPersonnage)
                    .orElseThrow(() -> new ElementIntrouvableException("personnage", idPersonnage));
        }

        // pas plus de 4 missions avec l'enum StatutMission.PLANIFIEE peut être
        // planifiées en même temps pour toutes les planettes
        if (missionRepository.getMissions().stream()
                .filter(m -> m.statut() == StatutMission.PLANIFIEE)
                .filter(m -> m.id() != mission.id())
                .count() >= 4) {
            throw new TropDeMissionsPlanifieesException("Trop de missions planifiées");
        }

        if (mission.equipage().size() > vaisseau.capacitePassagers() + 1) {
            throw new EquipageTropNombreuxException(vaisseau, mission.equipage().size());
        }

        Optional<Mission> autreMission = missionRepository.getMissionByIdVaisseau(vaisseau.id())
                .filter(enCours -> enCours.id() != mission.id());
        if (autreMission.isPresent()) {
            throw new VaisseauDejaEngageException(vaisseau, autreMission.get());
        }

        if (!vaisseau.pilotes().isEmpty() && vaisseau.pilotes().stream().noneMatch(mission.equipage()::contains)) {
            throw new VaisseauSansPiloteException(vaisseau);
        }
    }
}
