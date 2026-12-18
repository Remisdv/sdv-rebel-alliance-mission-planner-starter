package com.supdevinci.rebelalliancemissionplanner.repository;

import java.util.List;
import java.util.Optional;

import com.supdevinci.rebelalliancemissionplanner.dto.dtosEntrant.VaisseauxApiDto;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.json.JsonMapper;

@Repository
@Primary
public class VaisseauRepositoryInAPI {
    private static final List<Vaisseau> VAISSEAUX = fetchVaisseauxFromApi();
    private final JsonMapper mapper;

    public VaisseauRepositoryInAPI (JsonMapper mapper) {
        this.mapper = mapper;
    }


    RestClient client = RestClient.builder().
        baseUrl("https://swapi.dev/api").
        build();

    @Override
    public List<Vaisseau> findAll() {
        return mapper.readValue(fetchVaisseauxFromApi().toString(), VaisseauxApiDto.class);
    }

    @Override
    public Optional<Vaisseau> findById(int id) {
        return VAISSEAUX.stream().filter(v -> v.id() == id).findFirst();
    }
    
    private VaisseauxApiDto fetchVaisseauxFromApi(){
        return client.get()
                .uri("/starships")
                .retrieve()
                .body(VaisseauxApiDto.class);
    }
}
