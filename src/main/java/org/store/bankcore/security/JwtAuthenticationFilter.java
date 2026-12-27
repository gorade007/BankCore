package org.store.bankcore.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import org.store.bankcore.repo.UserCredentialRepository;
import org.store.bankcore.entity.UserCredential;

import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserCredentialRepository credentialRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UserCredentialRepository credentialRepository
    ) {
        this.jwtService = jwtService;
        this.credentialRepository = credentialRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = header.substring(7);

            Claims claims = jwtService.validateAndExtractClaims(token);

            Long customerId = Long.valueOf(claims.getSubject());

            UserCredential credential = credentialRepository
                    .findByCustomerId(customerId)
                    .orElseThrow(
                            () -> new IllegalArgumentException(
                                    "Customer credentials not found"
                            )
                    );

            // Initialize/touch customer proxy fields while session is active
            credential.getCustomer().getStatus();
            credential.getCustomer().getEmail();

            if (!Boolean.TRUE.equals(credential.getEnabled())
                    || !"ACTIVE".equals(
                    credential.getCustomer().getStatus()
            )) {
                throw new IllegalArgumentException(
                        "Customer account inactive"
                );
            }

            String role = credential.getRole();

            if (!"CUSTOMER".equals(role) && !"ADMIN".equals(role)) {
                throw new IllegalArgumentException("Invalid role");
            }

            if (!role.equals(claims.get("role", String.class))) {
                throw new IllegalArgumentException("Role mismatch");
            }

            String email = credential.getCustomer().getEmail();

            if (!email.equals(claims.get("email", String.class))) {
                throw new IllegalArgumentException("Email mismatch");
            }

            var authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + role)
            );

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            customerId.toString(),
                            null,
                            authorities
                    );

            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);

            SecurityContextHolder.setContext(context);

        } catch (JwtException | IllegalArgumentException ex) {

            SecurityContextHolder.clearContext();

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");

            response.getWriter().write(
                    "{\"error\":\"Invalid or expired authentication token\"}"
            );

            return;
        }

        filterChain.doFilter(request, response);
    }
}