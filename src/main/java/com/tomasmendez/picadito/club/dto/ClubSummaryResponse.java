package com.tomasmendez.picadito.club.dto;

import com.tomasmendez.picadito.club.Club;

public record ClubSummaryResponse(
        Long id,
        String name,
        String address,
        String city,
        String phone) {

    public static ClubSummaryResponse from(Club club) {
        return new ClubSummaryResponse(club.getId(), club.getName(), club.getAddress(),
                club.getCity(), club.getPhone());
    }
}
