package com.tomasmendez.picadito.user;

import java.util.List;

import com.tomasmendez.picadito.user.dto.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/owners")
@Tag(name = "Admin - Owners", description = "Club owner approval")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class OwnerApprovalController {

    private final OwnerApprovalService ownerApprovalService;

    public OwnerApprovalController(OwnerApprovalService ownerApprovalService) {
        this.ownerApprovalService = ownerApprovalService;
    }

    @GetMapping("/pending")
    @Operation(summary = "List club owners pending approval")
    @ApiResponse(responseCode = "200", description = "Pending owners, oldest first")
    @ApiResponse(responseCode = "403", description = "Admin role required")
    public List<UserResponse> pending() {
        return ownerApprovalService.findPendingOwners();
    }

    @PatchMapping("/{id}/approve")
    @Operation(summary = "Approve a pending club owner")
    @ApiResponse(responseCode = "200", description = "Owner approved")
    @ApiResponse(responseCode = "404", description = "User not found")
    @ApiResponse(responseCode = "409", description = "User is not a pending owner")
    public UserResponse approve(@PathVariable Long id) {
        return ownerApprovalService.approve(id);
    }

    @PatchMapping("/{id}/reject")
    @Operation(summary = "Reject a pending club owner")
    @ApiResponse(responseCode = "200", description = "Owner rejected")
    @ApiResponse(responseCode = "404", description = "User not found")
    @ApiResponse(responseCode = "409", description = "User is not a pending owner")
    public UserResponse reject(@PathVariable Long id) {
        return ownerApprovalService.reject(id);
    }
}
