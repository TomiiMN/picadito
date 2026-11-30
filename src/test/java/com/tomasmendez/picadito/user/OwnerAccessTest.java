package com.tomasmendez.picadito.user;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@ExtendWith(MockitoExtension.class)
class OwnerAccessTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OwnerAccess ownerAccess;

    private JwtAuthenticationToken authenticationFor(String userId) {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "HS256").subject(userId).build();
        return new JwtAuthenticationToken(jwt);
    }

    @Test
    void approvedOwnerShouldBeAllowed() {
        User owner = new User("club@mail.com", "hash", "Club Owner", null, Role.OWNER);
        owner.approveOwner();
        given(userRepository.findById(5L)).willReturn(Optional.of(owner));

        assertThat(ownerAccess.isApproved(authenticationFor("5"))).isTrue();
    }

    @Test
    void pendingOwnerShouldNotBeAllowed() {
        User owner = new User("club@mail.com", "hash", "Club Owner", null, Role.OWNER);
        given(userRepository.findById(5L)).willReturn(Optional.of(owner));

        assertThat(ownerAccess.isApproved(authenticationFor("5"))).isFalse();
    }
}
