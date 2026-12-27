package org.store.bankcore.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import java.util.Map;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;
import org.store.bankcore.dto.LoginRequest;
import org.store.bankcore.dto.LoginResponse;
import org.store.bankcore.service.AuthService;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authService.login(request);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/me")
    public ResponseEntity<Map<String, String>> getCurrentUser(
            Authentication authentication
    ) {

        return ResponseEntity.ok(
                Map.of(
                        "customerId",
                        authentication.getName(),
                        "message",
                        "JWT authentication successful"
                )
        );
    }
}