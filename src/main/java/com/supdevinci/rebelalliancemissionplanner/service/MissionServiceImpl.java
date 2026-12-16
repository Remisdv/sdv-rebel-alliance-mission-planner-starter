package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.EquipageTropNombreuxException;
import com.supdevinci.rebelalliancemissionplanner.exception.VaisseauDejaEngageException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;

import java.util.List;
import java.util.Optional;

// Règles métier, sans Spring : le bean est déclaré dans config/MissionConfig.
public class MissionServiceImpl implements MissionService {
    private final MissionRepository missionRepository;
    private final VaisseauRepository vaisseauRepository;
    private final PlaneteRepository planeteRepository;
    private final PersonnageRepository personnageRepository;

    public MissionServiceImpl (MissionRepository missionRepository, VaisseauRepository vaisseauRepository, PlaneteRepository planeteRepository, PersonnageRepository personnageRepository){
        this.missionRepository = missionRepository;
        this.vaisseauRepository = vaisseauRepository;
        this.personnageRepository = personnageRepository;
        this.planeteRepository = planeteRepository;
    }

    @Override
    public List<Mission> getMissions() {
        return missionRepository.getMissions();
    }

    @Override
    public Optional<Mission> getMission(int id){
        return missionRepository.getMissionById(id);
    }

    @Override
    public Mission createMissionService(String nom, int idPlanete, int idVaisseau, List<Integer> idsEquipage) {
        // id 0 = pas encore enregistrée ; le stockage attribue le vrai identifiant
        Mission mission = new Mission(0, nom, idPlanete, idVaisseau, idsEquipage);
        verifierRegles(mission);
        return missionRepository.createMission(mission);
    }

    @Override
    public void updateMissionService(int idMission, String nom, int idPlanete, int idVaisseau, List<Integer> idsEquipage){
        Mission missionModifiee = new Mission(idMission, nom, idPlanete, idVaisseau, idsEquipage);
        verifierRegles(missionModifiee);
        missionRepository.updateMission(idMission, missionModifiee);
    }

    @Override
    public void deleteMissionService(int id){
        missionRepository.deleteMission(id);
    }

    private void verifierRegles(Mission mission) {
        // R1 : tout doit exister dans le catalogue
        planeteRepository.findById(mission.idPlanete())
                .orElseThrow(() -> new ElementIntrouvableException("planète", mission.idPlanete()));
        Vaisseau vaisseau = vaisseauRepository.findById(mission.idVaisseau())
                .orElseThrow(() -> new ElementIntrouvableException("vaisseau", mission.idVaisseau()));
        for (int idPersonnage : mission.equipage()) {
            personnageRepository.findById(idPersonnage)
                    .orElseThrow(() -> new ElementIntrouvableException("personnage", idPersonnage));
        }

        // R2 : capacitePassagers = places hors pilote, donc capacité + 1 personnes au plus
        if (mission.equipage().size() > vaisseau.capacitePassagers() + 1) {
            throw new EquipageTropNombreuxException(vaisseau, mission.equipage().size());
        }

        // R3 : le vaisseau ne doit être engagé sur aucune autre mission
        Optional<Mission> autreMission = missionRepository.getMissionByIdVaisseau(vaisseau.id())
                .filter(enCours -> enCours.id() != mission.id());
        if (autreMission.isPresent()) {
            throw new VaisseauDejaEngageException(vaisseau, autreMission.get());
        }
    }
}
