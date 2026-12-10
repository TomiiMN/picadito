package com.tomasmendez.picadito.club;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class CourtTest {

    private Court newCourt(Long clubId) {
        return new Court(clubId, "Cancha 1", Sport.PADEL, "Sintético", true,
                90, new BigDecimal("24000.00"));
    }

    @Test
    void newCourtShouldBeActive() {
        assertThat(newCourt(10L).isActive()).isTrue();
    }

    @Test
    void updateShouldReplaceCourtDataButKeepTheClub() {
        Court court = newCourt(10L);

        court.update("Cancha Central", Sport.FUTBOL5, null, false,
                60, new BigDecimal("30000.00"));

        assertThat(court.getName()).isEqualTo("Cancha Central");
        assertThat(court.getSport()).isEqualTo(Sport.FUTBOL5);
        assertThat(court.getSurface()).isNull();
        assertThat(court.isCovered()).isFalse();
        assertThat(court.getSlotDurationMinutes()).isEqualTo(60);
        assertThat(court.getBasePrice()).isEqualByComparingTo("30000");
        assertThat(court.getClubId()).isEqualTo(10L);
    }

    @Test
    void deactivateShouldBeIdempotent() {
        Court court = newCourt(10L);

        court.deactivate();
        court.deactivate();

        assertThat(court.isActive()).isFalse();
    }

    @Test
    void courtShouldBelongOnlyToItsClub() {
        Court court = newCourt(Long.valueOf(1000));

        assertThat(court.belongsTo(Long.valueOf(1000))).isTrue();
        assertThat(court.belongsTo(11L)).isFalse();
    }
}
