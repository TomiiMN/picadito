package com.tomasmendez.picadito.club;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;

import com.tomasmendez.picadito.auth.WebSecurityTestConfig;
import com.tomasmendez.picadito.club.dto.CourtRequest;
import com.tomasmendez.picadito.club.dto.CourtResponse;
import com.tomasmendez.picadito.shared.exception.ConflictException;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import java.util.List;

@WebMvcTest(CourtController.class)
@Import(WebSecurityTestConfig.class)
class CourtControllerTest {

    private static final String VALID_BODY = """
            {"name": "Cancha 1", "sport": "PADEL", "surface": "Sintético",
             "covered": true, "slotDurationMinutes": 90, "basePrice": 24000.00}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CourtService courtService;

    @MockitoBean(name = "ownerAccess")
    private OwnerAccess ownerAccess;

    private RequestPostProcessor user(String role) {
        return jwt().jwt(token -> token.subject("5"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private CourtResponse court(boolean active) {
        return new CourtResponse(20L, 10L, "Cancha 1", Sport.PADEL, "Sintético", true,
                90, new BigDecimal("24000.00"), active, Instant.now());
    }

    @Test
    void approvedOwnerShouldCreateCourt() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(courtService.create(eq(10L), eq(5L), any(CourtRequest.class))).willReturn(court(true));

        mockMvc.perform(post("/api/clubs/10/courts").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(20))
                .andExpect(jsonPath("$.clubId").value(10))
                .andExpect(jsonPath("$.sport").value("PADEL"))
                .andExpect(jsonPath("$.active").value(true));

        verify(courtService).create(eq(10L), eq(5L), any(CourtRequest.class));
    }

    @Test
    void playerShouldGet403WithoutCheckingOwnerStatus() throws Exception {
        mockMvc.perform(post("/api/clubs/10/courts").with(user("PLAYER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        verifyNoInteractions(ownerAccess, courtService);
    }

    @Test
    void requestWithoutTokenShouldGet401() throws Exception {
        mockMvc.perform(post("/api/clubs/10/courts")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void missingAndOutOfRangeFieldsShouldGet400() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);

        mockMvc.perform(post("/api/clubs/10/courts").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "", "slotDurationMinutes": 5, "basePrice": -1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.length()").value(5));

        verifyNoInteractions(courtService);
    }

    @Test
    void unknownSportShouldGet400() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);

        mockMvc.perform(post("/api/clubs/10/courts").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY.replace("PADEL", "BASQUET")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));

        verifyNoInteractions(courtService);
    }

    @Test
    void duplicatedNameShouldGet409() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(courtService.create(eq(10L), eq(5L), any(CourtRequest.class)))
                .willThrow(new ConflictException(ErrorCode.COURT_NAME_ALREADY_EXISTS,
                        "A court named 'Cancha 1' already exists in this club"));

        mockMvc.perform(post("/api/clubs/10/courts").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COURT_NAME_ALREADY_EXISTS"));
    }

    @Test
    void ownerShouldUpdateACourt() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(courtService.update(eq(10L), eq(20L), eq(5L), any(CourtRequest.class)))
                .willReturn(court(true));

        mockMvc.perform(put("/api/clubs/10/courts/20").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Cancha 1"));
    }

    @Test
    void ownerShouldGet403WhenTheClubIsNotTheirs() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(courtService.update(eq(10L), eq(20L), eq(5L), any(CourtRequest.class)))
                .willThrow(new ForbiddenOperationException(ErrorCode.NOT_RESOURCE_OWNER,
                        "You can only modify your own clubs"));

        mockMvc.perform(put("/api/clubs/10/courts/20").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("NOT_RESOURCE_OWNER"));
    }

    @Test
    void ownerShouldDeactivateACourt() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(courtService.deactivate(10L, 20L, 5L)).willReturn(court(false));

        mockMvc.perform(patch("/api/clubs/10/courts/20/deactivate").with(user("OWNER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void deactivatingACourtOutsideTheClubShouldGet404() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(courtService.deactivate(10L, 99L, 5L))
                .willThrow(new ResourceNotFoundException("Court", 99L));

        mockMvc.perform(patch("/api/clubs/10/courts/99/deactivate").with(user("OWNER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }

    @Test
    void anonymousUserShouldListActiveCourts() throws Exception {
        given(courtService.listActive(10L)).willReturn(List.of(court(true)));

        mockMvc.perform(get("/api/clubs/10/courts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Cancha 1"))
                .andExpect(jsonPath("$[0].sport").value("PADEL"));
    }

    @Test
    void listingCourtsOfAnUnknownClubShouldGet404() throws Exception {
        given(courtService.listActive(99L)).willThrow(new ResourceNotFoundException("Club", 99L));

        mockMvc.perform(get("/api/clubs/99/courts"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }
}
