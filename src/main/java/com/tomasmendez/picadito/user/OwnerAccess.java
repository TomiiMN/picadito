package com.tomasmendez.picadito.user;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component("ownerAccess")
public class OwnerAccess {

    private final UserRepository userRepository;

    public OwnerAccess(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public boolean isApproved(Authentication authentication) {
        if (!(authentication.getPrincipal() instanceof Jwt jwt)) {
            return false;
        }
        return userRepository.findById(Long.valueOf(jwt.getSubject()))
                .map(User::isApprovedOwner)
                .orElse(false);
    }
}
