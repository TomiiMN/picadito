package com.tomasmendez.picadito.club;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.time.LocalTime;

import org.junit.jupiter.api.Test;

class OpeningHoursTest {

    private static final LocalTime EIGHT = LocalTime.of(8, 0);
    private static final LocalTime ELEVEN_PM = LocalTime.of(23, 0);

    @Test
    void openDayShouldKeepItsTimes() {
        OpeningHours hours = new OpeningHours(10L, DayOfWeek.MONDAY, false, EIGHT, ELEVEN_PM);

        assertThat(hours.isClosed()).isFalse();
        assertThat(hours.getOpenTime()).isEqualTo(EIGHT);
        assertThat(hours.getCloseTime()).isEqualTo(ELEVEN_PM);
    }

    @Test
    void closedDayShouldHaveNoTimes() {
        OpeningHours hours = new OpeningHours(10L, DayOfWeek.SUNDAY, true, null, null);

        assertThat(hours.isClosed()).isTrue();
        assertThat(hours.getOpenTime()).isNull();
        assertThat(hours.getCloseTime()).isNull();
    }

    @Test
    void openingAfterClosingShouldBeRejected() {
        assertThatThrownBy(() -> new OpeningHours(10L, DayOfWeek.MONDAY, false, ELEVEN_PM, EIGHT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void openingAtTheSameTimeAsClosingShouldBeRejected() {
        assertThatThrownBy(() -> new OpeningHours(10L, DayOfWeek.MONDAY, false, EIGHT, EIGHT))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void openDayWithoutTimesShouldBeRejected() {
        assertThatThrownBy(() -> new OpeningHours(10L, DayOfWeek.MONDAY, false, EIGHT, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void closedDayWithTimesShouldBeRejected() {
        assertThatThrownBy(() -> new OpeningHours(10L, DayOfWeek.SUNDAY, true, EIGHT, ELEVEN_PM))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void updateShouldCloseAnOpenDayAndKeepTheClubAndDay() {
        OpeningHours hours = new OpeningHours(10L, DayOfWeek.MONDAY, false, EIGHT, ELEVEN_PM);

        hours.update(true, null, null);

        assertThat(hours.isClosed()).isTrue();
        assertThat(hours.getOpenTime()).isNull();
        assertThat(hours.getClubId()).isEqualTo(10L);
        assertThat(hours.getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
    }

    @Test
    void invalidUpdateShouldLeaveTheDayUnchanged() {
        OpeningHours hours = new OpeningHours(10L, DayOfWeek.MONDAY, false, EIGHT, ELEVEN_PM);

        assertThatThrownBy(() -> hours.update(false, ELEVEN_PM, EIGHT))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(hours.getOpenTime()).isEqualTo(EIGHT);
        assertThat(hours.getCloseTime()).isEqualTo(ELEVEN_PM);
    }
}
