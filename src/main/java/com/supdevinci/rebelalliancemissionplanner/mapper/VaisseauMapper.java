package com.supdevinci.rebelalliancemissionplanner.mapper;

import java.util.List;

import com.supdevinci.rebelalliancemissionplanner.dto.dtosEntrant.VaisseauApiDto;
import com.supdevinci.rebelalliancemissionplanner.model.Vaisseau;

public final class VaisseauMapper {

    private VaisseauMapper() {
    }

    public static Vaisseau toVaisseau(VaisseauApiDto dto) {
        int id = extraireId(dto.url());
        int capacite = parserNombre(dto.crew()) + parserNombre(dto.passengers());
        return new Vaisseau(id, dto.name(), capacite, List.of());
    }

    public static List<Vaisseau> toVaisseaux(List<VaisseauApiDto> dtos) {
        return dtos.stream().map(VaisseauMapper::toVaisseau).toList();
    }

    static int extraireId(String url) {
        String sansSlashFinal = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
        return Integer.parseInt(sansSlashFinal.substring(sansSlashFinal.lastIndexOf('/') + 1));
    }

    /**
     * SWAPI renvoie des chaînes : "843,342" -> 843342 ; "30-165" -> 165 (valeur
     * haute) ;
     * "n/a", "unknown", "" -> 0.
     */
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
