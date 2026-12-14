package com.tomasmendez.picadito.club.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.tomasmendez.picadito.club.OpeningHours;

public record OpeningHoursResponse(Long clubId, List<DayHours> days) {

    public static OpeningHoursResponse from(Long clubId, Collection<OpeningHours> week) {
        return new OpeningHoursResponse(clubId, week.stream().map(DayHours::from).toList());
    }

    public record DayHours(
            DayOfWeek dayOfWeek,
            boolean closed,
            @JsonFormat(pattern = "HH:mm") LocalTime openTime,
            @JsonFormat(pattern = "HH:mm") LocalTime closeTime) {

        static DayHours from(OpeningHours hours) {
            return new DayHours(hours.getDayOfWeek(), hours.isClosed(),
                    hours.getOpenTime(), hours.getCloseTime());
        }
    }
}
