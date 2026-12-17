package com.tomasmendez.picadito.club;

import java.util.List;

import com.tomasmendez.picadito.club.dto.CourtRequest;
import com.tomasmendez.picadito.club.dto.CourtResponse;
import com.tomasmendez.picadito.shared.exception.ConflictException;
import com.tomasmendez.picadito.shared.exception.ErrorCode;
import com.tomasmendez.picadito.shared.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourtService {

    private static final Logger log = LoggerFactory.getLogger(CourtService.class);

    private final CourtRepository courtRepository;
    private final ClubService clubService;

    public CourtService(CourtRepository courtRepository, ClubService clubService) {
        this.courtRepository = courtRepository;
        this.clubService = clubService;
    }

    @Transactional(readOnly = true)
    public List<CourtResponse> listActive(Long clubId) {
        clubService.findClub(clubId);
        return courtRepository.findByClubIdAndActiveTrueOrderByName(clubId).stream()
                .map(CourtResponse::from)
                .toList();
    }

    @Transactional
    public CourtResponse create(Long clubId, Long userId, CourtRequest request) {
        clubService.findOwnedClub(clubId, userId);
        if (courtRepository.existsByClubIdAndName(clubId, request.name())) {
            throw nameAlreadyExists(request.name());
        }
        Court court = new Court(clubId, request.name(), request.sport(), request.surface(),
                request.covered(), request.slotDurationMinutes(), request.basePrice());
        Court saved = courtRepository.save(court);
        log.info("Court {} created in club {} by owner {}", saved.getId(), clubId, userId);
        return CourtResponse.from(saved);
    }

    @Transactional
    public CourtResponse update(Long clubId, Long courtId, Long userId, CourtRequest request) {
        Court court = findOwnedCourt(clubId, courtId, userId);
        if (courtRepository.existsByClubIdAndNameAndIdNot(clubId, request.name(), courtId)) {
            throw nameAlreadyExists(request.name());
        }
        court.update(request.name(), request.sport(), request.surface(),
                request.covered(), request.slotDurationMinutes(), request.basePrice());
        log.info("Court {} updated in club {} by owner {}", courtId, clubId, userId);
        return CourtResponse.from(court);
    }

    @Transactional
    public CourtResponse deactivate(Long clubId, Long courtId, Long userId) {
        Court court = findOwnedCourt(clubId, courtId, userId);
        court.deactivate();
        log.info("Court {} deactivated in club {} by owner {}", courtId, clubId, userId);
        return CourtResponse.from(court);
    }

    private Court findOwnedCourt(Long clubId, Long courtId, Long userId) {
        clubService.findOwnedClub(clubId, userId);
        return courtRepository.findById(courtId)
                .filter(court -> court.belongsTo(clubId))
                .orElseThrow(() -> new ResourceNotFoundException("Court", courtId));
    }

    private ConflictException nameAlreadyExists(String name) {
        return new ConflictException(ErrorCode.COURT_NAME_ALREADY_EXISTS,
                "A court named '" + name + "' already exists in this club");
    }
}
