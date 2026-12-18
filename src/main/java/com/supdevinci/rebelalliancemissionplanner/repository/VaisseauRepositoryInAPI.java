package com.supdevinci.rebelalliancemissionplanner.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.supdevinci.rebelalliancemissionplanner.dto.dtosEntrant.VaisseauApiDto;
import com.supdevinci.rebelalliancemissionplanner.dto.dtosEntrant.VaisseauxApiDto;
import com.supdevinci.rebelalliancemissionplanner.mapper.VaisseauMapper;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;

@Repository
@Primary
public class VaisseauRepositoryInAPI implements VaisseauRepository {

    private static final String BASE_URL = "https://swapi.dev/api";

    private final RestClient client;

    public VaisseauRepositoryInAPI(RestClient.Builder builder) {
        this.client = builder.baseUrl(BASE_URL).build();
    }

    @Override
    public List<Vaisseau> findAll() {
        return VaisseauMapper.toVaisseaux(fetchTousLesVaisseaux());
    }

    @Override
    public Optional<Vaisseau> findById(int id) {
        VaisseauApiDto dto = client.get()
                .uri("/starships/{id}/", id)
                .retrieve()
                .onStatus(status -> status.value() == 404, (req, res) -> { })
                .body(VaisseauApiDto.class);
        if (dto == null || dto.url() == null) {
            return Optional.empty();
        }
        return Optional.of(VaisseauMapper.toVaisseau(dto));
    }

    /** SWAPI est paginé (10 par page) : on suit le lien "next" jusqu'à la dernière page. */
    private List<VaisseauApiDto> fetchTousLesVaisseaux() {
        List<VaisseauApiDto> tous = new ArrayList<>();
        VaisseauxApiDto page = client.get().uri("/starships/").retrieve().body(VaisseauxApiDto.class);
        while (page != null) {
            tous.addAll(page.results());
            if (page.next() == null) {
                break;
            }
            page = client.get().uri(page.next()).retrieve().body(VaisseauxApiDto.class);
        }
        return tous;
    }
}
