package com.enjoy.api.domain.auth.dto;

public record TokenResponse(
        String accessToken,
        String refreshToken
) {}
