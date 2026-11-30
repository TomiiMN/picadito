package com.tomasmendez.picadito.auth;

import java.util.Locale;

import com.tomasmendez.picadito.auth.dto.AuthResponse;
import com.tomasmendez.picadito.auth.dto.LoginRequest;
import com.tomasmendez.picadito.auth.dto.RegisterRequest;
import com.tomasmendez.picadito.shared.exception.ConflictException;
import com.tomasmendez.picadito.shared.exception.ErrorCode;
import com.tomasmendez.picadito.shared.exception.InvalidCredentialsException;
import com.tomasmendez.picadito.user.Role;
import com.tomasmendez.picadito.user.User;
import com.tomasmendez.picadito.user.UserRepository;
import com.tomasmendez.picadito.user.dto.UserResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final String dummyPasswordHash;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.dummyPasswordHash = passwordEncoder.encode("dummy-password-for-timing-protection");
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        return createUser(request, Role.PLAYER);
    }

    @Transactional
    public UserResponse registerOwner(RegisterRequest request) {
        return createUser(request, Role.OWNER);
    }

    private UserResponse createUser(RegisterRequest request, Role role) {
        String email = normalizeEmail(request.email());

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException(ErrorCode.EMAIL_ALREADY_REGISTERED,
                    "Email is already registered");
        }

        User user = new User(
                email,
                passwordEncoder.encode(request.password()),
                request.fullName().trim(),
                request.phone(),
                role);

        User saved = userRepository.save(user);
        log.info("New {} registered with id {}", role, saved.getId());
        return UserResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(normalizeEmail(request.email())).orElse(null);

        String hashToCheck = user != null ? user.getPasswordHash() : dummyPasswordHash;
        boolean passwordMatches = passwordEncoder.matches(request.password(), hashToCheck);

        if (user == null || !passwordMatches) {
            log.warn("Failed login attempt");
            throw new InvalidCredentialsException();
        }

        log.info("User {} logged in", user.getId());
        return tokenService.issueToken(user);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
