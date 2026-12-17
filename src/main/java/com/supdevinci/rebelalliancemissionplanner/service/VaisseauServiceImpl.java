package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;
import com.supdevinci.rebelalliancemissionplanner.repository.VaisseauRepository;

import java.util.List;
import java.util.Optional;

public class VaisseauServiceImpl implements VaisseauService {
    private final VaisseauRepository vaisseauRepository;

    public VaisseauServiceImpl(VaisseauRepository vaisseauRepository) {
        this.vaisseauRepository = vaisseauRepository;
    }

    @Override
    public List<Vaisseau> getVaisseaux() {
        return vaisseauRepository.findAll();
    }

    @Override
    public Optional<Vaisseau> getVaisseau(int id) {
        return vaisseauRepository.findById(id);
    }
}
