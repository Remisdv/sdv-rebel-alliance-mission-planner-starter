package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauDto;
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
    public List<VaisseauDto> getVaisseaux() {
        return vaisseauRepository.findAll().stream().map(VaisseauDto::from).toList();
    }

    @Override
    public Optional<VaisseauDto> getVaisseau(int id) {
        return vaisseauRepository.findById(id).map(VaisseauDto::from);
    }
}
