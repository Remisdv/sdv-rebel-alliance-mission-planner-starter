package com.supdevinci.rebelalliancemissionplanner.service;

import com.supdevinci.rebelalliancemissionplanner.dto.PlaneteDto;
import com.supdevinci.rebelalliancemissionplanner.model.Planete;

import java.util.List;
import java.util.Optional;

public interface PlaneteService {

    List<PlaneteDto> getPlanetes();
    Optional<PlaneteDto> getPlanete(int id);
}
