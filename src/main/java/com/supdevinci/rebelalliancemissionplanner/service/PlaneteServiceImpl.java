package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;
import com.supdevinci.rebelalliancemissionplanner.repository.PlaneteRepository;

import java.util.List;
import java.util.Optional;

public class PlaneteServiceImpl implements PlaneteService {
    private final PlaneteRepository planeteRepository;

    public PlaneteServiceImpl(PlaneteRepository planeteRepository) {
        this.planeteRepository = planeteRepository;
    }

    @Override
    public List<Planete> getPlanetes() {
        return planeteRepository.findAll();
    }

    @Override
    public Optional<Planete> getPlanete(int id) {
        return planeteRepository.findById(id);
    }
}
