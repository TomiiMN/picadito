package com.tomasmendez.picadito.club;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import com.tomasmendez.picadito.club.dto.ClubRequest;
import com.tomasmendez.picadito.club.dto.ClubResponse;
import com.tomasmendez.picadito.shared.exception.ErrorCode;
import com.tomasmendez.picadito.shared.exception.ForbiddenOperationException;
import com.tomasmendez.picadito.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verifyNoInteractions;
import java.util.List;
import com.tomasmendez.picadito.club.dto.ClubSummaryResponse;
import com.tomasmendez.picadito.shared.exception.InvalidRequestException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class ClubServiceTest {

    @Mock
    private ClubRepository clubRepository;

    @InjectMocks
    private ClubService clubService;

    private final ClubRequest request =
            new ClubRequest("Club Nuevo", "Calle Falsa 123", "Córdoba", "3515550000");

    private Club existingClub(Long ownerId) {
        return new Club(ownerId, "La Cancha", "Av. Siempre Viva 742", "Rosario", "3415551234");
    }

    @Test
    void createShouldAssignTheAuthenticatedOwner() {
        given(clubRepository.save(any(Club.class))).willAnswer(invocation -> invocation.getArgument(0));

        ClubResponse response = clubService.create(5L, request);

        ArgumentCaptor<Club> captor = ArgumentCaptor.forClass(Club.class);
        verify(clubRepository).save(captor.capture());
        assertThat(captor.getValue().getOwnerId()).isEqualTo(5L);
        assertThat(response.name()).isEqualTo("Club Nuevo");
        assertThat(response.active()).isTrue();
    }

    @Test
    void ownerShouldUpdateTheirOwnClub() {
        Club club = existingClub(5L);
        given(clubRepository.findById(10L)).willReturn(Optional.of(club));

        ClubResponse response = clubService.update(10L, 5L, request);

        assertThat(response.name()).isEqualTo("Club Nuevo");
        assertThat(club.getCity()).isEqualTo("Córdoba");
    }

    @Test
    void anotherOwnerShouldNotUpdateTheClub() {
        Club club = existingClub(5L);
        given(clubRepository.findById(10L)).willReturn(Optional.of(club));

        assertThatThrownBy(() -> clubService.update(10L, 6L, request))
                .isInstanceOf(ForbiddenOperationException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_RESOURCE_OWNER);

        assertThat(club.getName()).isEqualTo("La Cancha");
    }

    @Test
    void updatingAMissingClubShouldFail() {
        given(clubRepository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> clubService.update(99L, 5L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchShouldMapClubsAndAddIdAsTieBreaker() {
        Pageable requested = PageRequest.of(1, 5, Sort.by("name"));
        given(clubRepository.findAll(any(Specification.class), any(Pageable.class)))
                .willReturn(new PageImpl<>(List.of(existingClub(5L)), requested, 6));

        Page<ClubSummaryResponse> page = clubService.search("rosario", Sport.PADEL, requested);

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(clubRepository).findAll(any(Specification.class), captor.capture());
        Pageable used = captor.getValue();
        assertThat(used.getPageNumber()).isEqualTo(1);
        assertThat(used.getPageSize()).isEqualTo(5);
        assertThat(used.getSort()).isEqualTo(Sort.by("name").and(Sort.by("id")));
        assertThat(page.getContent()).extracting(ClubSummaryResponse::name).containsExactly("La Cancha");
        assertThat(page.getTotalElements()).isEqualTo(6);
    }

    @Test
    void searchShouldRejectSortingByAPropertyNotAllowed() {
        Pageable requested = PageRequest.of(0, 20, Sort.by("ownerId"));

        assertThatThrownBy(() -> clubService.search(null, null, requested))
                .isInstanceOf(InvalidRequestException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.INVALID_SORT_PROPERTY);

        verifyNoInteractions(clubRepository);
    }
}
