package com.tomasmendez.picadito.club;

import java.util.Set;

import com.tomasmendez.picadito.club.dto.ClubRequest;
import com.tomasmendez.picadito.club.dto.ClubResponse;
import com.tomasmendez.picadito.club.dto.ClubSummaryResponse;
import com.tomasmendez.picadito.shared.exception.ErrorCode;
import com.tomasmendez.picadito.shared.exception.ForbiddenOperationException;
import com.tomasmendez.picadito.shared.exception.InvalidRequestException;
import com.tomasmendez.picadito.shared.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClubService {

    private static final Logger log = LoggerFactory.getLogger(ClubService.class);

    static final Set<String> SORTABLE_PROPERTIES = Set.of("name", "city", "createdAt");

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

    @Transactional(readOnly = true)
    public Page<ClubSummaryResponse> search(String city, Sport sport, Pageable pageable) {
        validateSort(pageable.getSort());
        Specification<Club> filters = ClubSpecifications.isActive()
                .and(ClubSpecifications.inCity(city))
                .and(ClubSpecifications.hasActiveCourtFor(sport));
        return clubRepository.findAll(filters, withStableOrder(pageable))
                .map(ClubSummaryResponse::from);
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

    private void validateSort(Sort sort) {
        for (Sort.Order order : sort) {
            if (!SORTABLE_PROPERTIES.contains(order.getProperty())) {
                throw new InvalidRequestException(ErrorCode.INVALID_SORT_PROPERTY,
                        "Cannot sort by '" + order.getProperty() + "'. Allowed: name, city, createdAt");
            }
        }
    }

    private Pageable withStableOrder(Pageable pageable) {
        Sort sort = pageable.getSort().and(Sort.by("id"));
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}
