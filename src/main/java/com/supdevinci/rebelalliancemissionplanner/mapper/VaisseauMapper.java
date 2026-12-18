package com.supdevinci.rebelalliancemissionplanner.mapper;

import java.util.List;
import java.util.stream.IntStream;

import com.supdevinci.rebelalliancemissionplanner.dto.dtosEntrant.VaisseauApiDto;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

public final class VaisseauMapper {

    private VaisseauMapper() {
    }

    public static Vaisseau toVaisseau(VaisseauApiDto dto, int id) {
        int capacite = parserNombre(dto.crew()) + parserNombre(dto.passengers());
        return new Vaisseau(id, dto.name(), capacite, List.of());
    }

    public static List<Vaisseau> toVaisseaux(List<VaisseauApiDto> dtos) {
        return IntStream.range(0, dtos.size())
                .mapToObj(i -> toVaisseau(dtos.get(i), i + 1))
                .toList();
    }

    static int parserNombre(String valeur) {
        if (valeur == null) {
            return 0;
        }
        String chiffres = valeur.replace(",", "").trim();
        if (chiffres.contains("-")) {
            chiffres = chiffres.substring(chiffres.lastIndexOf('-') + 1).trim();
        }
        try {
            return Integer.parseInt(chiffres);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
