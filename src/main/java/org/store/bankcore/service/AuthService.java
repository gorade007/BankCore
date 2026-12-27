package org.store.bankcore.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.store.bankcore.repo.UserCredentialRepository;
import org.store.bankcore.dto.LoginRequest;
import org.store.bankcore.dto.LoginResponse;
import org.store.bankcore.entity.UserCredential;
import org.store.bankcore.security.JwtService;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserCredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 1. Find credentials
        UserCredential credential = credentialRepository
                .findByCustomerEmail(email)
                .orElseThrow(this::invalidCredentials);

        // 2. Verify password
        boolean passwordMatches = passwordEncoder.matches(
                request.password(),
                credential.getPasswordHash()
        );

        if (!passwordMatches) {
            throw invalidCredentials();
        }

        // 3. Check account status
        if (!Boolean.TRUE.equals(credential.getEnabled())
                || !"ACTIVE".equals(credential.getCustomer().getStatus())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is disabled"
            );
        }

        Long customerId=credential.getCustomer().getId();
        String emailAddress = credential.getCustomer().getEmail();
        String role = credential.getRole();

        String token = jwtService.generateToken(customerId, emailAddress, role);
        // 4. Return login result
        return new LoginResponse(
                "Login successful",
                customerId,
                emailAddress,
                role,
                token,
                "Bearer",
                jwtService.getExpirationSeconds()
        );
    }

    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid email or password"
        );
    }
}