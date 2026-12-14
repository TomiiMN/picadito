package com.tomasmendez.picadito.club.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OpeningHoursRequest(
        @NotNull
        @Size(min = 7, max = 7, message = "must contain the 7 days of the week")
        List<@NotNull @Valid DayHours> days) {

    @AssertTrue(message = "each day of the week must appear exactly once")
    public boolean isEachDayOnce() {
        if (days == null) {
            return true;
        }
        return days.stream()
                .filter(Objects::nonNull)
                .map(DayHours::dayOfWeek)
                .filter(Objects::nonNull)
                .distinct()
                .count() == days.size();
    }

    public record DayHours(
            @NotNull DayOfWeek dayOfWeek,
            @NotNull Boolean closed,
            LocalTime openTime,
            LocalTime closeTime) {

        @AssertTrue(message = "a closed day cannot have openTime or closeTime")
        public boolean isClosedWithoutTimes() {
            return !Boolean.TRUE.equals(closed) || (openTime == null && closeTime == null);
        }

        @AssertTrue(message = "an open day needs openTime before closeTime")
        public boolean isOpenBeforeClose() {
            return !Boolean.FALSE.equals(closed)
                    || (openTime != null && closeTime != null && openTime.isBefore(closeTime));
        }
    }
}
