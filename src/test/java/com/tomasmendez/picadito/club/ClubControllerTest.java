package com.tomasmendez.picadito.club;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import com.tomasmendez.picadito.auth.WebSecurityTestConfig;
import com.tomasmendez.picadito.club.dto.ClubRequest;
import com.tomasmendez.picadito.club.dto.ClubResponse;
import com.tomasmendez.picadito.shared.exception.ErrorCode;
import com.tomasmendez.picadito.shared.exception.ForbiddenOperationException;
import com.tomasmendez.picadito.shared.exception.ResourceNotFoundException;
import com.tomasmendez.picadito.user.OwnerAccess;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.times;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import java.util.List;
import com.tomasmendez.picadito.club.dto.ClubSummaryResponse;
import com.tomasmendez.picadito.shared.exception.InvalidRequestException;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@WebMvcTest(ClubController.class)
@Import(WebSecurityTestConfig.class)
class ClubControllerTest {

    private static final String VALID_BODY = """
            {"name": "La Cancha", "address": "Av. Siempre Viva 742",
             "city": "Rosario", "phone": "3415551234"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClubService clubService;

    @MockitoBean(name = "ownerAccess")
    private OwnerAccess ownerAccess;

    private RequestPostProcessor user(String role) {
        return jwt().jwt(token -> token.subject("5"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private ClubResponse club() {
        return new ClubResponse(10L, 5L, "La Cancha", "Av. Siempre Viva 742",
                "Rosario", "3415551234", true, Instant.now());
    }

    @Test
    void approvedOwnerShouldCreateClub() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(clubService.create(eq(5L), any(ClubRequest.class))).willReturn(club());

        mockMvc.perform(post("/api/clubs").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.ownerId").value(5));

        verify(clubService).create(eq(5L), any(ClubRequest.class));
    }

    @Test
    void ownerNotApprovedShouldGet403() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(false);

        mockMvc.perform(post("/api/clubs").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        verifyNoInteractions(clubService);
    }

    @Test
    void playerShouldGet403WithoutCheckingOwnerStatus() throws Exception {
        mockMvc.perform(post("/api/clubs").with(user("PLAYER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());

        verifyNoInteractions(ownerAccess, clubService);
    }

    @Test
    void requestWithoutTokenShouldGet401() throws Exception {
        mockMvc.perform(post("/api/clubs")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void blankFieldsShouldGet400() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);

        mockMvc.perform(post("/api/clubs").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "address": "", "city": "", "phone": ""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.length()").value(4));

        verifyNoInteractions(clubService);
    }

    @Test
    void ownerShouldUpdateTheirClub() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(clubService.update(eq(10L), eq(5L), any(ClubRequest.class))).willReturn(club());

        mockMvc.perform(put("/api/clubs/10").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("La Cancha"));
    }

    @Test
    void ownerShouldGet403WhenUpdatingAnotherOwnersClub() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(clubService.update(eq(10L), eq(5L), any(ClubRequest.class)))
                .willThrow(new ForbiddenOperationException(ErrorCode.NOT_RESOURCE_OWNER,
                        "You can only modify your own clubs"));

        mockMvc.perform(put("/api/clubs/10").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_RESOURCE_OWNER"));
    }

    @Test
    void updatingAMissingClubShouldGet404() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(clubService.update(eq(99L), eq(5L), any(ClubRequest.class)))
                .willThrow(new ResourceNotFoundException("Club", 99L));

        mockMvc.perform(put("/api/clubs/99").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void anonymousUserShouldSearchClubsWithFilters() throws Exception {
        ClubSummaryResponse summary = new ClubSummaryResponse(10L, "La Cancha",
                "Av. Siempre Viva 742", "Rosario", "3415551234");
        given(clubService.search(eq("rosario"), eq(Sport.PADEL), any(Pageable.class)))
                .willReturn(new PageImpl<>(List.of(summary), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/api/clubs").param("city", "rosario").param("sport", "PADEL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("La Cancha"))
                .andExpect(jsonPath("$.content[0].ownerId").doesNotExist())
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void searchShouldDefaultToTwentyByNameAndCapThePageSize() throws Exception {
        given(clubService.search(isNull(), isNull(), any(Pageable.class)))
                .willReturn(new PageImpl<>(List.of()));
        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);

        mockMvc.perform(get("/api/clubs")).andExpect(status().isOk());
        mockMvc.perform(get("/api/clubs").param("size", "500")).andExpect(status().isOk());

        verify(clubService, times(2)).search(isNull(), isNull(), captor.capture());
        Pageable byDefault = captor.getAllValues().get(0);
        assertThat(byDefault.getPageSize()).isEqualTo(20);
        assertThat(byDefault.getSort()).isEqualTo(Sort.by("name"));
        assertThat(captor.getAllValues().get(1).getPageSize()).isEqualTo(50);
    }

    @Test
    void unknownSportShouldGet400() throws Exception {
        mockMvc.perform(get("/api/clubs").param("sport", "BASQUET"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(clubService);
    }

    @Test
    void sortingByAPropertyNotAllowedShouldGet400() throws Exception {
        given(clubService.search(isNull(), isNull(), any(Pageable.class)))
                .willThrow(new InvalidRequestException(ErrorCode.INVALID_SORT_PROPERTY, "Cannot sort"));

        mockMvc.perform(get("/api/clubs").param("sort", "ownerId"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_SORT_PROPERTY"));
    }
}
