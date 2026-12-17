package com.supdevinci.rebelalliancemissionplanner.dto;

import java.util.List;

public record MissionRequest(String nom, int idPlanete, int idVaisseau, List<Integer> equipage) {
}
