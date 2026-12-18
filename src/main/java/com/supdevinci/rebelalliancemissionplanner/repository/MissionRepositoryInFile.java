package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.StockageException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Actif quand application.yml contient missions.stockage: fichier
@Repository
@ConditionalOnProperty(name = "missions.stockage", havingValue = "fichier")
public class MissionRepositoryInFile implements MissionRepository {

    private final JsonMapper mapper;
    private final Path chemin;

    public MissionRepositoryInFile(JsonMapper mapper, @Value("${missions.fichier}") String fichier) {
        this.mapper = mapper;
        this.chemin = Path.of(fichier).toAbsolutePath();
    }

    @Override
    public List<Mission> getMissions() {
        // Fichier absent (premier lancement) : liste vide, le fichier sera créé à la première écriture.
        if (!Files.exists(chemin)) {
            return new ArrayList<>();
        }
        JsonMissions jsonMissions = mapper.readValue(chemin, JsonMissions.class);
        return new ArrayList<>(jsonMissions.missions());
    }

    @Override
    public Optional<Mission> getMissionById(int id) {
        return getMissions().stream().filter(mission -> mission.getId() == id).findFirst();
    }

    @Override
    public Mission createMission(Mission mission) {
        List<Mission> missions = getMissions();
        int nouvelId = missions.stream().mapToInt(Mission::getId).max().orElse(0) + 1;
        Mission enregistree = new Mission(nouvelId, mission.getNom(), mission.getIdPlanete(),
                mission.getIdVaisseau(), mission.getEquipage());
        missions.add(enregistree);
        ecrire(missions);
        return enregistree;
    }

    @Override
    public void updateMission(Mission missionModifiee) {
        List<Mission> missions = getMissions();
        if (missions.stream().noneMatch(mission -> mission.getId() == missionModifiee.getId())) {
            throw new ElementIntrouvableException("mission", missionModifiee.getId());
        }
        missions.replaceAll(m -> m.getId() == missionModifiee.getId() ? missionModifiee : m);
        ecrire(missions);
    }

    @Override
    public void deleteMission(int id) {
        List<Mission> missions = getMissions();
        if (missions.stream().noneMatch(mission -> mission.getId() == id)) {
            throw new ElementIntrouvableException("mission", id);
        }
        missions.removeIf(mission -> mission.getId() == id);
        ecrire(missions);
    }

    // Crée le dossier s'il n'existe pas, puis écrit toute la liste.
    private void ecrire(List<Mission> missions) {
        try {
            Files.createDirectories(chemin.getParent());
        } catch (IOException e) {
            throw new StockageException("Impossible de créer le dossier " + chemin.getParent());
        }
        mapper.writerWithDefaultPrettyPrinter().writeValue(chemin.toFile(), new JsonMissions(missions));
    }
}
