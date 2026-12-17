package com.supdevinci.rebelalliancemissionplanner.dto;

import com.supdevinci.rebelalliancemissionplanner.model.Personnage;

public record PersonnageDto(int id, String nom) {

    public static PersonnageDto from(Personnage personnage){
        return new PersonnageDto(personnage.id(), personnage.nom());
    }
}
