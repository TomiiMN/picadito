package com.tomasmendez.picadito.club;

import com.tomasmendez.picadito.club.dto.ClubRequest;
import com.tomasmendez.picadito.club.dto.ClubResponse;
import com.tomasmendez.picadito.shared.exception.ErrorCode;
import com.tomasmendez.picadito.shared.exception.ForbiddenOperationException;
import com.tomasmendez.picadito.shared.exception.ResourceNotFoundException;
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

    @Transactional
    public ClubResponse update(Long clubId, Long userId, ClubRequest request) {
        Club club = findOwnedClub(clubId, userId);
        club.update(request.name(), request.address(), request.city(), request.phone());
        log.info("Club {} updated by owner {}", clubId, userId);
        return ClubResponse.from(club);
    }

    public Club findClub(Long clubId) {
        return clubRepository.findById(clubId)
                .orElseThrow(() -> new ResourceNotFoundException("Club", clubId));
    }

    public Club findOwnedClub(Long clubId, Long userId) {
        Club club = findClub(clubId);
        if (!club.isOwnedBy(userId)) {
            throw new ForbiddenOperationException(ErrorCode.NOT_RESOURCE_OWNER,
                    "You can only modify your own clubs");
        }
        return club;
    }
}
