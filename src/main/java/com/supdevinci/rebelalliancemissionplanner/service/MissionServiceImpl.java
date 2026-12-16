package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Personnage;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;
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
    public void createMissionService(int id, String nom, Planete planete, Vaisseau vaisseau, List<Personnage> equipage) {
        Vaisseau vaisseauMission = vaisseauRepository.findById(vaisseau.id()).orElseThrow(() -> new IllegalArgumentException("Le vaisseau " + vaisseau.id() + " n'existe pas"));
        if (vaisseauMission.capacitePassagers() < equipage.size()-1){
            throw new IllegalArgumentException("Le vaisseau " + vaisseau.id() + " n'a pas assez de place pour l'équipage");
        }
        if (missionRepository.getMissionByIdVaisseau(vaisseau.id()).isPresent()){
            throw new IllegalArgumentException("Le vaisseau " + vaisseau.id() + " est déjà en mission");
        }
        if (planeteRepository.findById(planete.id()).isEmpty()){
            throw new IllegalArgumentException("La planète " + planete.id() + " n'existe pas");
        }
        if (personnageRepository.findAll().stream().noneMatch(personnage -> personnage.id() == equipage.get(0).id())){
            throw new IllegalArgumentException("Le personnage " + equipage.get(0).id() + " n'existe pas");
        }

        Mission missionCree = new Mission(id,  nom + id, planete.id(), vaisseau.id(), equipage.stream().map(Personnage::id).toList());
        missionRepository.createMission(missionCree);

    }

    @Override
    public void updateMissionService(int id, String nom, Planete planete, Vaisseau vaisseau, List<Personnage> equipage){
        Mission missionModifiee = new Mission(id,  nom + id, planete.id(), vaisseau.id(), equipage.stream().map(Personnage::id).toList());
        missionRepository.updateMission(id, missionModifiee);
    }

    @Override
    public void deleteMissionService(int id){
        missionRepository.deleteMission(id);
    }

}
