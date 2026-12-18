package com.supdevinci.rebelalliancemissionplanner.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.supdevinci.rebelalliancemissionplanner.dto.dtosEntrant.VaisseauApiDto;
import com.supdevinci.rebelalliancemissionplanner.dto.dtosEntrant.VaisseauxApiDto;
import com.supdevinci.rebelalliancemissionplanner.exception.CatalogueIndisponibleException;
import com.supdevinci.rebelalliancemissionplanner.mapper.VaisseauMapper;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClientException;

@Repository
@ConditionalOnProperty(name = "vaisseaux.source", havingValue = "api")
public class VaisseauRepositoryInAPI implements VaisseauRepository {

    private final RestClient client;

    public VaisseauRepositoryInAPI(RestClient.Builder builder, @Value("${api.swappi-url}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    @Override
    public List<Vaisseau> findAll() {
        return VaisseauMapper.toVaisseaux(fetchTousLesVaisseaux());
    }

    @Override
    public Optional<Vaisseau> findById(int id) {
        return findAll().stream().filter(v -> v.id() == id).findFirst();
    }

    private List<VaisseauApiDto> fetchTousLesVaisseaux() {
        try {
            List<VaisseauApiDto> tous = new ArrayList<>();
            VaisseauxApiDto page = client.get().uri("/starships/").retrieve().body(VaisseauxApiDto.class);
            while (page != null) {
                if (page.results() != null) {
                    tous.addAll(page.results());
                }
                if (page.next() == null) {
                    break;
                }
                page = client.get().uri(page.next()).retrieve().body(VaisseauxApiDto.class);
            }
            return tous;
        } catch (RestClientException | IllegalArgumentException e) {
            throw new CatalogueIndisponibleException("Erreur lors de la récupération des vaisseaux depuis l'API" + e.getMessage(), e);
        }
    }
}
