package com.tomasmendez.picadito.club.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.tomasmendez.picadito.club.Court;
import com.tomasmendez.picadito.club.Sport;

public record CourtResponse(
        Long id,
        Long clubId,
        String name,
        Sport sport,
        String surface,
        boolean covered,
        int slotDurationMinutes,
        BigDecimal basePrice,
        boolean active,
        Instant createdAt) {

    public static CourtResponse from(Court court) {
        return new CourtResponse(court.getId(), court.getClubId(), court.getName(),
                court.getSport(), court.getSurface(), court.isCovered(),
                court.getSlotDurationMinutes(), court.getBasePrice(),
                court.isActive(), court.getCreatedAt());
    }
}
