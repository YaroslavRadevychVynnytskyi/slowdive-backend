package com.slowdive.domain.dto.request;

import jakarta.validation.constraints.NotEmpty;

public record AuthenticationUserRequest(
        @NotEmpty
        String username,
        String password
) {
}
