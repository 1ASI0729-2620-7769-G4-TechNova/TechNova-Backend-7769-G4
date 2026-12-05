package com.technova.washtrack.iam.infrastructure.tokens.jwt;

import org.springframework.security.core.Authentication;

import com.technova.washtrack.iam.application.internal.outboundservices.tokens.TokenService;

import jakarta.servlet.http.HttpServletRequest;

public interface BearerTokenService extends TokenService {
    String getBearerTokenFrom(HttpServletRequest request);
    String generateToken(Authentication authentication);
}
