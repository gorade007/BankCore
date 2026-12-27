package org.store.bankcore.dto;

public record LoginResponse(

        String message,
        Long customerId,
        String email,
        String role,
        String accessToken,
        String tokenType,
        long expiresIn

) {
}
