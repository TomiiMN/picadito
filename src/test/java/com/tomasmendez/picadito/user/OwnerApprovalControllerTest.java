package com.tomasmendez.picadito.user;

import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import com.tomasmendez.picadito.auth.WebSecurityTestConfig;
import com.tomasmendez.picadito.user.dto.UserResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OwnerApprovalController.class)
@Import(WebSecurityTestConfig.class)
class OwnerApprovalControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OwnerApprovalService ownerApprovalService;

    private UserResponse owner(OwnerStatus status) {
        return new UserResponse(5L, "club@mail.com", "Club Owner", null,
                Role.OWNER, status, Instant.now());
    }

    @Test
    void adminShouldListPendingOwners() throws Exception {
        given(ownerApprovalService.findPendingOwners()).willReturn(List.of(owner(OwnerStatus.PENDING)));

        mockMvc.perform(get("/api/admin/owners/pending")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(5))
                .andExpect(jsonPath("$[0].ownerStatus").value("PENDING"));
    }

    @Test
    void adminShouldApproveOwner() throws Exception {
        given(ownerApprovalService.approve(5L)).willReturn(owner(OwnerStatus.APPROVED));

        mockMvc.perform(patch("/api/admin/owners/5/approve")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerStatus").value("APPROVED"));
    }

    @Test
    void nonAdminShouldGet403AndNeverReachTheService() throws Exception {
        mockMvc.perform(get("/api/admin/owners/pending")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_OWNER"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        verifyNoInteractions(ownerApprovalService);
    }
}
