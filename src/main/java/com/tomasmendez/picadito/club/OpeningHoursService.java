package com.tomasmendez.picadito.club;

import java.time.DayOfWeek;
import java.util.EnumMap;
import java.util.Map;

import com.tomasmendez.picadito.club.dto.OpeningHoursRequest;
import com.tomasmendez.picadito.club.dto.OpeningHoursResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OpeningHoursService {

    private static final Logger log = LoggerFactory.getLogger(OpeningHoursService.class);

    private final OpeningHoursRepository openingHoursRepository;
    private final ClubService clubService;

    public OpeningHoursService(OpeningHoursRepository openingHoursRepository, ClubService clubService) {
        this.openingHoursRepository = openingHoursRepository;
        this.clubService = clubService;
    }

    @Transactional(readOnly = true)
    public OpeningHoursResponse getWeek(Long clubId) {
        clubService.findClub(clubId);
        return OpeningHoursResponse.from(clubId,
                openingHoursRepository.findByClubIdOrderByDayOfWeek(clubId));
    }

    @Transactional
    public OpeningHoursResponse replaceWeek(Long clubId, Long userId, OpeningHoursRequest request) {
        clubService.findOwnedClub(clubId, userId);

        Map<DayOfWeek, OpeningHours> week = new EnumMap<>(DayOfWeek.class);
        openingHoursRepository.findByClubIdOrderByDayOfWeek(clubId)
                .forEach(hours -> week.put(hours.getDayOfWeek(), hours));

        for (OpeningHoursRequest.DayHours day : request.days()) {
            OpeningHours hours = week.get(day.dayOfWeek());
            if (hours == null) {
                week.put(day.dayOfWeek(), openingHoursRepository.save(new OpeningHours(
                        clubId, day.dayOfWeek(), day.closed(), day.openTime(), day.closeTime())));
            } else {
                hours.update(day.closed(), day.openTime(), day.closeTime());
            }
        }

        log.info("Opening hours of club {} replaced by owner {}", clubId, userId);
        return OpeningHoursResponse.from(clubId, week.values());
    }
}
