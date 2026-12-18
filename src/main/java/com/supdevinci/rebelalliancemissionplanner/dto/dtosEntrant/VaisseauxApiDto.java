package com.supdevinci.rebelalliancemissionplanner.dto.dtosEntrant;

import java.util.List;

public record VaisseauxApiDto(int count, String next, String previous, List<VaisseauApiDto> results) {
}
