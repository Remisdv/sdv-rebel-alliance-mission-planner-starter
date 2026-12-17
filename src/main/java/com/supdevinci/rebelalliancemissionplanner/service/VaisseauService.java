package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.VaisseauDto;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.List;
import java.util.Optional;

public interface VaisseauService {

    List<VaisseauDto> getVaisseaux();
    Optional<VaisseauDto> getVaisseau(int id);
}
