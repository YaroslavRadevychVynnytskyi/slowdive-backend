package com.slowdive.domain.dto.response;

import java.util.UUID;

public record RegisterUserResponse(
        UUID id,
        String username,
        String email
) {
}
