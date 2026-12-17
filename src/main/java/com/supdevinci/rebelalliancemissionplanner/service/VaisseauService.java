package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.List;
import java.util.Optional;

public interface VaisseauService {

    List<Vaisseau> getVaisseaux();
    Optional<Vaisseau> getVaisseau(int id);
}
