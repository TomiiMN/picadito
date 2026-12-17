package com.tomasmendez.picadito.club;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import java.math.BigDecimal;
import java.util.Optional;

import com.tomasmendez.picadito.club.dto.CourtRequest;
import com.tomasmendez.picadito.club.dto.CourtResponse;
import com.tomasmendez.picadito.shared.exception.ConflictException;
import com.tomasmendez.picadito.shared.exception.ErrorCode;
import com.tomasmendez.picadito.shared.exception.ForbiddenOperationException;
import com.tomasmendez.picadito.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class CourtServiceTest {

    @Mock
    private CourtRepository courtRepository;

    @Mock
    private ClubService clubService;

    @InjectMocks
    private CourtService courtService;

    private final CourtRequest request = new CourtRequest("Cancha 1", Sport.PADEL,
            "Sintético", true, 90, new BigDecimal("24000.00"));

    private Court existingCourt(Long clubId) {
        return new Court(clubId, "Cancha Vieja", Sport.FUTBOL5, "Cemento", false,
                60, new BigDecimal("18000.00"));
    }

    private ForbiddenOperationException notOwner() {
        return new ForbiddenOperationException(ErrorCode.NOT_RESOURCE_OWNER,
                "You can only modify your own clubs");
    }

    @Test
    void createShouldSaveAnActiveCourtInTheClub() {
        given(courtRepository.save(any(Court.class))).willAnswer(invocation -> invocation.getArgument(0));

        CourtResponse response = courtService.create(10L, 5L, request);

        verify(clubService).findOwnedClub(10L, 5L);
        ArgumentCaptor<Court> captor = ArgumentCaptor.forClass(Court.class);
        verify(courtRepository).save(captor.capture());
        assertThat(captor.getValue().getClubId()).isEqualTo(10L);
        assertThat(response.name()).isEqualTo("Cancha 1");
        assertThat(response.sport()).isEqualTo(Sport.PADEL);
        assertThat(response.active()).isTrue();
    }

    @Test
    void createInAnotherOwnersClubShouldFailWithoutSaving() {
        willThrow(notOwner()).given(clubService).findOwnedClub(10L, 6L);

        assertThatThrownBy(() -> courtService.create(10L, 6L, request))
                .isInstanceOf(ForbiddenOperationException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_RESOURCE_OWNER);

        verifyNoInteractions(courtRepository);
    }

    @Test
    void createWithADuplicatedNameShouldFail() {
        given(courtRepository.existsByClubIdAndName(10L, "Cancha 1")).willReturn(true);

        assertThatThrownBy(() -> courtService.create(10L, 5L, request))
                .isInstanceOf(ConflictException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.COURT_NAME_ALREADY_EXISTS);

        verify(courtRepository, never()).save(any());
    }

    @Test
    void ownerShouldUpdateACourtOfTheirClub() {
        Court court = existingCourt(10L);
        given(courtRepository.findById(20L)).willReturn(Optional.of(court));

        CourtResponse response = courtService.update(10L, 20L, 5L, request);

        assertThat(response.name()).isEqualTo("Cancha 1");
        assertThat(court.getSport()).isEqualTo(Sport.PADEL);
        assertThat(court.getBasePrice()).isEqualByComparingTo("24000");
    }

    @Test
    void updateWithANameUsedByAnotherCourtShouldFail() {
        Court court = existingCourt(10L);
        given(courtRepository.findById(20L)).willReturn(Optional.of(court));
        given(courtRepository.existsByClubIdAndNameAndIdNot(10L, "Cancha 1", 20L)).willReturn(true);

        assertThatThrownBy(() -> courtService.update(10L, 20L, 5L, request))
                .isInstanceOf(ConflictException.class);

        assertThat(court.getName()).isEqualTo("Cancha Vieja");
    }

    @Test
    void updatingACourtOfAnotherClubShouldFailAsNotFound() {
        given(courtRepository.findById(20L)).willReturn(Optional.of(existingCourt(11L)));

        assertThatThrownBy(() -> courtService.update(10L, 20L, 5L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updatingAMissingCourtShouldFail() {
        given(courtRepository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> courtService.update(10L, 99L, 5L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void ownershipShouldBeCheckedBeforeLookingForTheCourt() {
        willThrow(notOwner()).given(clubService).findOwnedClub(10L, 6L);

        assertThatThrownBy(() -> courtService.deactivate(10L, 20L, 6L))
                .isInstanceOf(ForbiddenOperationException.class);

        verifyNoInteractions(courtRepository);
    }

    @Test
    void ownerShouldDeactivateACourtOfTheirClub() {
        Court court = existingCourt(10L);
        given(courtRepository.findById(20L)).willReturn(Optional.of(court));

        CourtResponse response = courtService.deactivate(10L, 20L, 5L);

        assertThat(response.active()).isFalse();
        assertThat(court.isActive()).isFalse();
    }

    @Test
    void listActiveShouldReturnTheActiveCourtsOfTheClub() {
        given(courtRepository.findByClubIdAndActiveTrueOrderByName(10L))
                .willReturn(List.of(existingCourt(10L)));

        List<CourtResponse> courts = courtService.listActive(10L);

        assertThat(courts).extracting(CourtResponse::name).containsExactly("Cancha Vieja");
    }

    @Test
    void listActiveOfAnUnknownClubShouldFail() {
        willThrow(new ResourceNotFoundException("Club", 99L)).given(clubService).findClub(99L);

        assertThatThrownBy(() -> courtService.listActive(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(courtRepository);
    }
}
