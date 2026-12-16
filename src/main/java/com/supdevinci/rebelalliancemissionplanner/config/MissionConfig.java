package com.supdevinci.rebelalliancemissionplanner.config;

import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import com.supdevinci.rebelalliancemissionplanner.service.MissionServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Le câblage Spring vit ici : le service métier, lui, ne dépend pas de Spring.
@Configuration
public class MissionConfig {

    @Bean
    public MissionService missionService(MissionRepository missionRepository, VaisseauRepository vaisseauRepository,
                                         PlaneteRepository planeteRepository, PersonnageRepository personnageRepository) {
        return new MissionServiceImpl(missionRepository, vaisseauRepository, planeteRepository, personnageRepository);
    }
}
