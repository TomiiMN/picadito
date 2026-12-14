package com.tomasmendez.picadito.club;

import com.tomasmendez.picadito.club.dto.OpeningHoursRequest;
import com.tomasmendez.picadito.club.dto.OpeningHoursResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clubs/{clubId}/opening-hours")
@Tag(name = "Opening hours", description = "Weekly opening hours of a club")
@SecurityRequirement(name = "bearerAuth")
public class OpeningHoursController {

    private final OpeningHoursService openingHoursService;

    public OpeningHoursController(OpeningHoursService openingHoursService) {
        this.openingHoursService = openingHoursService;
    }

    @GetMapping
    @Operation(summary = "Get the weekly opening hours of a club")
    @ApiResponse(responseCode = "200", description = "Configured days, Monday first (empty if none yet)")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "404", description = "Club not found")
    public OpeningHoursResponse getWeek(@PathVariable Long clubId) {
        return openingHoursService.getWeek(clubId);
    }

    @PutMapping
    @PreAuthorize("hasRole('OWNER') and @ownerAccess.isApproved(authentication)")
    @Operation(summary = "Replace the weekly opening hours of a club owned by the authenticated owner",
            description = "Send all 7 days. A closed day has no times; an open day needs openTime before closeTime.")
    @ApiResponse(responseCode = "200", description = "Opening hours replaced")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Approved owner required, and the club must be theirs")
    @ApiResponse(responseCode = "404", description = "Club not found")
    public OpeningHoursResponse replaceWeek(@PathVariable Long clubId,
                                            @AuthenticationPrincipal Jwt jwt,
                                            @Valid @RequestBody OpeningHoursRequest request) {
        return openingHoursService.replaceWeek(clubId, Long.valueOf(jwt.getSubject()), request);
    }
}
