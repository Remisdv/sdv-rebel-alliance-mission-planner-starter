package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.model.Planete;

import java.util.List;
import java.util.Optional;

public interface PlaneteService {

    List<Planete> getPlanetes();
    Optional<Planete> getPlanete(int id);
}
