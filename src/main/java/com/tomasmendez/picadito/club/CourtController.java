package com.tomasmendez.picadito.club;

import java.util.List;

import com.tomasmendez.picadito.club.dto.CourtRequest;
import com.tomasmendez.picadito.club.dto.CourtResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clubs/{clubId}/courts")
@Tag(name = "Courts", description = "Public court listing and court management for club owners")
public class CourtController {

    private final CourtService courtService;

    public CourtController(CourtService courtService) {
        this.courtService = courtService;
    }

    @GetMapping
    @Operation(summary = "List the active courts of a club (public)")
    @ApiResponse(responseCode = "200", description = "Active courts sorted by name (empty if none)")
    @ApiResponse(responseCode = "404", description = "Club not found")
    public List<CourtResponse> listActive(@PathVariable Long clubId) {
        return courtService.listActive(clubId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('OWNER') and @ownerAccess.isApproved(authentication)")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a court in a club owned by the authenticated owner")
    @ApiResponse(responseCode = "201", description = "Court created")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Approved owner required, and the club must be theirs")
    @ApiResponse(responseCode = "404", description = "Club not found")
    @ApiResponse(responseCode = "409", description = "A court with that name already exists in the club")
    public CourtResponse create(@PathVariable Long clubId,
                                @AuthenticationPrincipal Jwt jwt,
                                @Valid @RequestBody CourtRequest request) {
        return courtService.create(clubId, Long.valueOf(jwt.getSubject()), request);
    }

    @PutMapping("/{courtId}")
    @PreAuthorize("hasRole('OWNER') and @ownerAccess.isApproved(authentication)")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update a court in a club owned by the authenticated owner")
    @ApiResponse(responseCode = "200", description = "Court updated")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Approved owner required, and the club must be theirs")
    @ApiResponse(responseCode = "404", description = "Club not found, or the court does not belong to it")
    @ApiResponse(responseCode = "409", description = "A court with that name already exists in the club")
    public CourtResponse update(@PathVariable Long clubId,
                                @PathVariable Long courtId,
                                @AuthenticationPrincipal Jwt jwt,
                                @Valid @RequestBody CourtRequest request) {
        return courtService.update(clubId, courtId, Long.valueOf(jwt.getSubject()), request);
    }

    @PatchMapping("/{courtId}/deactivate")
    @PreAuthorize("hasRole('OWNER') and @ownerAccess.isApproved(authentication)")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Deactivate a court (soft delete) in a club owned by the authenticated owner")
    @ApiResponse(responseCode = "200", description = "Court deactivated")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Approved owner required, and the club must be theirs")
    @ApiResponse(responseCode = "404", description = "Club not found, or the court does not belong to it")
    public CourtResponse deactivate(@PathVariable Long clubId,
                                    @PathVariable Long courtId,
                                    @AuthenticationPrincipal Jwt jwt) {
        return courtService.deactivate(clubId, courtId, Long.valueOf(jwt.getSubject()));
    }
}
