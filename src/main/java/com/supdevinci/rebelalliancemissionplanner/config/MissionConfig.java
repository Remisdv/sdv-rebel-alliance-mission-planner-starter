package com.supdevinci.rebelalliancemissionplanner.config;

import com.supdevinci.rebelalliancemissionplanner.repository.MissionRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PersonnageRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;
import com.supdevinci.rebelalliancemissionplanner.service.MissionService;
import com.supdevinci.rebelalliancemissionplanner.service.MissionServiceImpl;
import com.supdevinci.rebelalliancemissionplanner.service.PersonnageService;
import com.supdevinci.rebelalliancemissionplanner.service.PersonnageServiceImpl;
import com.supdevinci.rebelalliancemissionplanner.service.PlaneteService;
import com.supdevinci.rebelalliancemissionplanner.service.PlaneteServiceImpl;
import com.supdevinci.rebelalliancemissionplanner.service.VaisseauService;
import com.supdevinci.rebelalliancemissionplanner.service.VaisseauServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MissionConfig {

    @Bean
    public MissionService missionService(MissionRepository missionRepository, VaisseauRepository vaisseauRepository,
                                         PlaneteRepository planeteRepository, PersonnageRepository personnageRepository) {
        return new MissionServiceImpl(missionRepository, vaisseauRepository, planeteRepository, personnageRepository);
    }

    @Bean
    public VaisseauService vaisseauService(VaisseauRepository vaisseauRepository) {
        return new VaisseauServiceImpl(vaisseauRepository);
    }

    @Bean
    public PlaneteService planeteService(PlaneteRepository planeteRepository) {
        return new PlaneteServiceImpl(planeteRepository);
    }

    @Bean
    public PersonnageService personnageService(PersonnageRepository personnageRepository) {
        return new PersonnageServiceImpl(personnageRepository);
    }
}
