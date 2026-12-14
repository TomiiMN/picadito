package com.tomasmendez.picadito.club;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import com.tomasmendez.picadito.club.dto.OpeningHoursRequest;
import com.tomasmendez.picadito.club.dto.OpeningHoursResponse;
import com.tomasmendez.picadito.shared.exception.ErrorCode;
import com.tomasmendez.picadito.shared.exception.ForbiddenOperationException;
import com.tomasmendez.picadito.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OpeningHoursServiceTest {

    private static final LocalTime EIGHT = LocalTime.of(8, 0);
    private static final LocalTime ELEVEN_PM = LocalTime.of(23, 0);

    @Mock
    private OpeningHoursRepository openingHoursRepository;

    @Mock
    private ClubService clubService;

    @InjectMocks
    private OpeningHoursService openingHoursService;

    /** Sunday closed, the rest open 08:00-23:00, sent from Sunday to Monday on purpose. */
    private OpeningHoursRequest weekStartingOnSunday() {
        List<OpeningHoursRequest.DayHours> days = Arrays.stream(DayOfWeek.values())
                .sorted((a, b) -> b.compareTo(a))
                .map(day -> day == DayOfWeek.SUNDAY
                        ? new OpeningHoursRequest.DayHours(day, true, null, null)
                        : new OpeningHoursRequest.DayHours(day, false, EIGHT, ELEVEN_PM))
                .toList();
        return new OpeningHoursRequest(days);
    }

    @Test
    void firstReplaceShouldCreateTheSevenDaysMondayFirst() {
        given(openingHoursRepository.findByClubIdOrderByDayOfWeek(10L)).willReturn(List.of());
        given(openingHoursRepository.save(any(OpeningHours.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        OpeningHoursResponse response = openingHoursService.replaceWeek(10L, 5L, weekStartingOnSunday());

        verify(clubService).findOwnedClub(10L, 5L);
        verify(openingHoursRepository, times(7)).save(any(OpeningHours.class));
        assertThat(response.clubId()).isEqualTo(10L);
        assertThat(response.days()).extracting(OpeningHoursResponse.DayHours::dayOfWeek)
                .containsExactly(DayOfWeek.values());
        assertThat(response.days().get(6).closed()).isTrue();
    }

    @Test
    void replaceShouldUpdateExistingDaysInsteadOfInsertingThemAgain() {
        OpeningHours monday = new OpeningHours(10L, DayOfWeek.MONDAY, true, null, null);
        given(openingHoursRepository.findByClubIdOrderByDayOfWeek(10L)).willReturn(List.of(monday));
        given(openingHoursRepository.save(any(OpeningHours.class)))
                .willAnswer(invocation -> invocation.getArgument(0));

        openingHoursService.replaceWeek(10L, 5L, weekStartingOnSunday());

        verify(openingHoursRepository, times(6)).save(any(OpeningHours.class));
        assertThat(monday.isClosed()).isFalse();
        assertThat(monday.getOpenTime()).isEqualTo(EIGHT);
        assertThat(monday.getCloseTime()).isEqualTo(ELEVEN_PM);
    }

    @Test
    void replaceInAnotherOwnersClubShouldFailWithoutTouchingTheSchedule() {
        willThrow(new ForbiddenOperationException(ErrorCode.NOT_RESOURCE_OWNER,
                "You can only modify your own clubs")).given(clubService).findOwnedClub(10L, 6L);

        assertThatThrownBy(() -> openingHoursService.replaceWeek(10L, 6L, weekStartingOnSunday()))
                .isInstanceOf(ForbiddenOperationException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_RESOURCE_OWNER);

        verifyNoInteractions(openingHoursRepository);
    }

    @Test
    void getWeekShouldReturnTheStoredDays() {
        given(openingHoursRepository.findByClubIdOrderByDayOfWeek(10L)).willReturn(List.of(
                new OpeningHours(10L, DayOfWeek.MONDAY, false, EIGHT, ELEVEN_PM)));

        OpeningHoursResponse response = openingHoursService.getWeek(10L);

        verify(clubService).findClub(10L);
        assertThat(response.days()).singleElement()
                .satisfies(day -> {
                    assertThat(day.dayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
                    assertThat(day.openTime()).isEqualTo(EIGHT);
                });
    }

    @Test
    void getWeekOfAnUnknownClubShouldFail() {
        given(clubService.findClub(99L)).willThrow(new ResourceNotFoundException("Club", 99L));

        assertThatThrownBy(() -> openingHoursService.getWeek(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(openingHoursRepository, never()).findByClubIdOrderByDayOfWeek(any());
    }
}
