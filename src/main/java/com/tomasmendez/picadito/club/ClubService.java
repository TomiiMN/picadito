package com.tomasmendez.picadito.club;

import com.tomasmendez.picadito.club.dto.ClubRequest;
import com.tomasmendez.picadito.club.dto.ClubResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClubService {

    private static final Logger log = LoggerFactory.getLogger(ClubService.class);

    private final ClubRepository clubRepository;

    public ClubService(ClubRepository clubRepository) {
        this.clubRepository = clubRepository;
    }

    @Transactional
    public ClubResponse create(Long ownerId, ClubRequest request) {
        Club club = new Club(ownerId, request.name(), request.address(),
                request.city(), request.phone());
        Club saved = clubRepository.save(club);
        log.info("Club {} created by owner {}", saved.getId(), ownerId);
        return ClubResponse.from(saved);
    }
}
