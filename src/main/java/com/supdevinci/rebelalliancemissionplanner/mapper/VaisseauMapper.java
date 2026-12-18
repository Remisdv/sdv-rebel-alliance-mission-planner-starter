package com.supdevinci.rebelalliancemissionplanner.mapper;

import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import com.supdevinci.rebelalliancemissionplanner.dto.dtosEntrant.VaisseauApiDto;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

public final class VaisseauMapper {

    private VaisseauMapper() {
    }

    public static Optional<Vaisseau> toVaisseau(VaisseauApiDto dto, int id) {
        if (dto == null || dto.name() == null || dto.name().isBlank()) {
            return Optional.empty();
        }
        long capacite = (long) parserNombre(dto.crew()) + parserNombre(dto.passengers());
        return Optional.of(new Vaisseau(id, dto.name(), (int) Math.min(capacite, Integer.MAX_VALUE), List.of()));
    }

    public static List<Vaisseau> toVaisseaux(List<VaisseauApiDto> dtos) {
        if (dtos == null) {
            return List.of();
        }
        return IntStream.range(0, dtos.size())
                .mapToObj(i -> toVaisseau(dtos.get(i), i + 1))
                .flatMap(Optional::stream)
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
            return Math.max(0, Integer.parseInt(chiffres));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
