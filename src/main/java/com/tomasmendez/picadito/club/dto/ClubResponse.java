package com.tomasmendez.picadito.club.dto;

import java.time.Instant;

import com.tomasmendez.picadito.club.Club;

public record ClubResponse(
        Long id,
        Long ownerId,
        String name,
        String address,
        String city,
        String phone,
        boolean active,
        Instant createdAt) {

    public static ClubResponse from(Club club) {
        return new ClubResponse(club.getId(), club.getOwnerId(), club.getName(),
                club.getAddress(), club.getCity(), club.getPhone(),
                club.isActive(), club.getCreatedAt());
    }
}
