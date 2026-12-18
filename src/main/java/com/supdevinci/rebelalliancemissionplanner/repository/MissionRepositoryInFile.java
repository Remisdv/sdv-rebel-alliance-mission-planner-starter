package com.supdevinci.rebelalliancemissionplanner.repository;

import com.supdevinci.rebelalliancemissionplanner.exception.ElementIntrouvableException;
import com.supdevinci.rebelalliancemissionplanner.exception.StockageException;
import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@Primary
@Repository
public class MissionRepositoryInFile implements MissionRepository {

    private final JsonMapper mapper;

    public MissionRepositoryInFile(JsonMapper mapper) {
        this.mapper = mapper;
    }

    Path chemin = Path.of("../data/missions.json");
    Path absolu = chemin.toAbsolutePath();
    Path dossier = absolu.getParent();

    @Override
    public List<Mission> getMissions() {
        verifierFichierExiste();
        JsonMissions jsonMissions =  mapper.readValue(chemin, JsonMissions.class);
        return jsonMissions.missions();
    }

    @Override
    public Optional<Mission> getMissionById(int id) {
        verifierFichierExiste();
        return getMissions().stream().filter(mission -> mission.getId() == id).findFirst();
    }

    @Override
    public Mission createMission(Mission mission) {
        verifieDossierExiste();
        List<Mission> missions = getMissions();
        missions.add(mission);
        mapper.writerWithDefaultPrettyPrinter().writeValue(chemin.toFile(), new JsonMissions(missions));
        return getMissionById(mission.getId())
                .orElseThrow(() -> new ElementIntrouvableException("mission", mission.getId()));
    }

    @Override
    public void updateMission(Mission missionModifiee) {
        List<Mission> missions = getMissions();
        if (missions.stream().noneMatch(mission -> mission.getId() == missionModifiee.getId())) {
            throw new ElementIntrouvableException("mission", missionModifiee.getId());
        }
        missions.replaceAll(m -> m.getId() == missionModifiee.getId() ? missionModifiee : m);
        mapper.writerWithDefaultPrettyPrinter().writeValue(chemin.toFile(), new JsonMissions(missions));
    }

    @Override
    public void deleteMission(int id) {
        List<Mission> missions = getMissions();
        if (missions.stream().noneMatch(mission -> mission.getId() == id)) {
            throw new ElementIntrouvableException("mission", id);
        }
        missions.removeIf(mission -> mission.getId() == id);
        mapper.writerWithDefaultPrettyPrinter().writeValue(chemin.toFile(), new JsonMissions(missions));
    }

    private void verifieDossierExiste() {
        if (!Files.exists(dossier)) {
            try {
                Files.createDirectories(chemin.toAbsolutePath().getParent());
            } catch (IOException e) {
                throw new StockageException("Impossible de créer le dossier " + dossier);
            }
        }
    }

    private void verifierFichierExiste () {
        if (!Files.exists(chemin)) {
            try {Files.createFile(chemin);}
            catch (IOException e) {
                throw new StockageException("Impossible de créer le fichier " + chemin);
            }
        }
    }
}
