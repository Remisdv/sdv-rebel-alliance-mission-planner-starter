package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Mission;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

import java.util.List;

public record VaisseauDto(int id, String nom, int capacitePassagers, List<Integer> pilotes) {
    public static VaisseauDto from(Vaisseau vaisseau) {
        return new VaisseauDto(vaisseau.id(), vaisseau.nom(), vaisseau.capacitePassagers(), vaisseau.pilotes());
    }
}
