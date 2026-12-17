package com.supdevinci.rebelalliancemissionplanner.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MissionTest {

    @Test
    void uneMissionSansNomNePeutPasEtreConstruite() {
        assertThatThrownBy(() -> new Mission(1, null, 1, 10, List.of(14))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Mission(1, "  ", 1, 10, List.of(14))).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void uneMissionSansEquipageNePeutPasEtreConstruite() {
        assertThatThrownBy(() -> new Mission(1, "Reco", 1, 10, List.of())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Mission(1, "Reco", 1, 10, null)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void lEquipageNePeutPasEtreModifieApresCoup() {
        List<Integer> equipage = new ArrayList<>(List.of(14));
        Mission mission = new Mission(1, "Reco", 1, 10, equipage);

        equipage.add(13);

        assertThat(mission.getEquipage()).containsExactly(14);
    }
}
