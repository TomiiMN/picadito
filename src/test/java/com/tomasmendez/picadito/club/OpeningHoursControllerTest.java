package com.tomasmendez.picadito.club;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import com.tomasmendez.picadito.auth.WebSecurityTestConfig;
import com.tomasmendez.picadito.club.dto.OpeningHoursRequest;
import com.tomasmendez.picadito.club.dto.OpeningHoursResponse;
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

@WebMvcTest(OpeningHoursController.class)
@Import(WebSecurityTestConfig.class)
class OpeningHoursControllerTest {

    private static final String VALID_WEEK = """
            {"days": [
              {"dayOfWeek": "MONDAY", "closed": false, "openTime": "08:00", "closeTime": "23:00"},
              {"dayOfWeek": "TUESDAY", "closed": false, "openTime": "08:00", "closeTime": "23:00"},
              {"dayOfWeek": "WEDNESDAY", "closed": false, "openTime": "08:00", "closeTime": "23:00"},
              {"dayOfWeek": "THURSDAY", "closed": false, "openTime": "08:00", "closeTime": "23:00"},
              {"dayOfWeek": "FRIDAY", "closed": false, "openTime": "08:00", "closeTime": "23:59"},
              {"dayOfWeek": "SATURDAY", "closed": false, "openTime": "09:30", "closeTime": "23:59"},
              {"dayOfWeek": "SUNDAY", "closed": true}
            ]}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OpeningHoursService openingHoursService;

    @MockitoBean(name = "ownerAccess")
    private OwnerAccess ownerAccess;

    private RequestPostProcessor user(String role) {
        return jwt().jwt(token -> token.subject("5"))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    private OpeningHoursResponse mondayOnly() {
        return new OpeningHoursResponse(10L, List.of(new OpeningHoursResponse.DayHours(
                DayOfWeek.MONDAY, false, LocalTime.of(8, 0), LocalTime.of(23, 0))));
    }

    @Test
    void approvedOwnerShouldReplaceTheWeek() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);
        given(openingHoursService.replaceWeek(eq(10L), eq(5L), any(OpeningHoursRequest.class)))
                .willReturn(mondayOnly());

        mockMvc.perform(put("/api/clubs/10/opening-hours").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_WEEK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.clubId").value(10))
                .andExpect(jsonPath("$.days[0].dayOfWeek").value("MONDAY"))
                .andExpect(jsonPath("$.days[0].openTime").value("08:00"))
                .andExpect(jsonPath("$.days[0].closeTime").value("23:00"));

        verify(openingHoursService).replaceWeek(eq(10L), eq(5L), any(OpeningHoursRequest.class));
    }

    @Test
    void playerShouldGet403WhenReplacingTheWeek() throws Exception {
        mockMvc.perform(put("/api/clubs/10/opening-hours").with(user("PLAYER"))
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_WEEK))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        verifyNoInteractions(ownerAccess, openingHoursService);
    }

    @Test
    void requestWithoutTokenShouldGet401() throws Exception {
        mockMvc.perform(put("/api/clubs/10/opening-hours")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_WEEK))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void openingAfterClosingShouldGet400() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);

        mockMvc.perform(put("/api/clubs/10/opening-hours").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_WEEK.replaceFirst("\"openTime\": \"08:00\"", "\"openTime\": \"23:30\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("days[0].openBeforeClose"));

        verifyNoInteractions(openingHoursService);
    }

    @Test
    void closedDayWithTimesShouldGet400() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);

        mockMvc.perform(put("/api/clubs/10/opening-hours").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_WEEK.replace("\"closed\": true}",
                                "\"closed\": true, \"openTime\": \"10:00\"}")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("days[6].closedWithoutTimes"));

        verifyNoInteractions(openingHoursService);
    }

    @Test
    void repeatedDayShouldGet400() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);

        mockMvc.perform(put("/api/clubs/10/opening-hours").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_WEEK.replace("TUESDAY", "MONDAY")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("eachDayOnce"));

        verifyNoInteractions(openingHoursService);
    }

    @Test
    void incompleteWeekShouldGet400() throws Exception {
        given(ownerAccess.isApproved(any())).willReturn(true);

        mockMvc.perform(put("/api/clubs/10/opening-hours").with(user("OWNER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"days": [{"dayOfWeek": "MONDAY", "closed": true}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("days"));

        verifyNoInteractions(openingHoursService);
    }

    @Test
    void anyAuthenticatedUserShouldGetTheWeek() throws Exception {
        given(openingHoursService.getWeek(10L)).willReturn(mondayOnly());

        mockMvc.perform(get("/api/clubs/10/opening-hours").with(user("PLAYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days[0].dayOfWeek").value("MONDAY"));
    }

    @Test
    void weekOfAnUnknownClubShouldGet404() throws Exception {
        given(openingHoursService.getWeek(99L)).willThrow(new ResourceNotFoundException("Club", 99L));

        mockMvc.perform(get("/api/clubs/99/opening-hours").with(user("PLAYER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"));
    }
}
