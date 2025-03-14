package com.slowdive.domain.dto.response;

public record AuthenticationUserResponse(
        String accessToken,
        String username
) {
}
