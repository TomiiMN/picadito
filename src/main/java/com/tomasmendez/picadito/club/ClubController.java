package com.tomasmendez.picadito.club;

import com.tomasmendez.picadito.club.dto.ClubRequest;
import com.tomasmendez.picadito.club.dto.ClubResponse;
import com.tomasmendez.picadito.club.dto.ClubSummaryResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/clubs")
@Tag(name = "Clubs", description = "Public club search and club management for owners")
public class ClubController {

    private final ClubService clubService;

    public ClubController(ClubService clubService) {
        this.clubService = clubService;
    }

    @GetMapping
    @Operation(summary = "Search active clubs (public)",
            description = "Filters are optional. City ignores case and accents. Sport matches clubs "
                    + "with at least one active court of that sport. Sortable by name, city and createdAt.")
    @ApiResponse(responseCode = "200", description = "Page of clubs (empty content if none match)")
    @ApiResponse(responseCode = "400", description = "Invalid sport or sort property")
    public PagedModel<ClubSummaryResponse> search(
            @Parameter(description = "City, e.g. cordoba") @RequestParam(required = false) String city,
            @Parameter(description = "Sport of at least one active court") @RequestParam(required = false) Sport sport,
            @ParameterObject @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return new PagedModel<>(clubService.search(city, sport, pageable));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('OWNER') and @ownerAccess.isApproved(authentication)")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Create a club owned by the authenticated owner")
    @ApiResponse(responseCode = "201", description = "Club created")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Owner role with approved status required")
    public ClubResponse create(@AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody ClubRequest request) {
        return clubService.create(Long.valueOf(jwt.getSubject()), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('OWNER') and @ownerAccess.isApproved(authentication)")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Update a club owned by the authenticated owner")
    @ApiResponse(responseCode = "200", description = "Club updated")
    @ApiResponse(responseCode = "400", description = "Invalid request data")
    @ApiResponse(responseCode = "401", description = "Missing or invalid token")
    @ApiResponse(responseCode = "403", description = "Approved owner required, and the club must be theirs")
    @ApiResponse(responseCode = "404", description = "Club not found")
    public ClubResponse update(@PathVariable Long id,
                               @AuthenticationPrincipal Jwt jwt,
                               @Valid @RequestBody ClubRequest request) {
        return clubService.update(id, Long.valueOf(jwt.getSubject()), request);
    }
}
