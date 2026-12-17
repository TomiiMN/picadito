package com.tomasmendez.picadito.club;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ClubTest {

    private Club newClub(Long ownerId) {
        return new Club(ownerId, "La Cancha", "Av. Siempre Viva 742", "Rosario", "3415551234");
    }

    @Test
    void newClubShouldBeActive() {
        assertThat(newClub(5L).isActive()).isTrue();
    }

    @Test
    void updateShouldReplaceClubData() {
        Club club = newClub(5L);

        club.update("Club Nuevo", "Calle Falsa 123", "Córdoba", "3515550000");

        assertThat(club.getName()).isEqualTo("Club Nuevo");
        assertThat(club.getAddress()).isEqualTo("Calle Falsa 123");
        assertThat(club.getCity()).isEqualTo("Córdoba");
        assertThat(club.getPhone()).isEqualTo("3515550000");
        assertThat(club.getOwnerId()).isEqualTo(5L);
    }

    @Test
    void clubShouldBeOwnedOnlyByItsOwner() {
        Club club = newClub(5L);

        assertThat(club.isOwnedBy(5L)).isTrue();
        assertThat(club.isOwnedBy(6L)).isFalse();
    }

    @Test
    void ownershipShouldCompareIdsByValueNotByReference() {
        Club club = newClub(Long.valueOf(1000));

        assertThat(club.isOwnedBy(Long.valueOf(1000))).isTrue();
    }

    @Test
    void cityShouldBeNormalizedForSearchOnCreateAndUpdate() {
        Club club = new Club(5L, "La Cancha", "Av. Siempre Viva 742", "  San Martín ", "3415551234");
        assertThat(club.getCityNormalized()).isEqualTo("san martin");

        club.update("La Cancha", "Av. Siempre Viva 742", "CÓRDOBA", "3415551234");
        assertThat(club.getCityNormalized()).isEqualTo("cordoba");
    }
}
