package com.slowdive.domain.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterUserRequest(
        @Size(min = 3, max = 64)
        String username,

        @Email
        String email,

        @Size(min = 8, message = "Password must be at least 8 characters long")
        @Pattern(regexp = "\\S+", message = "Password must not contain whitespace")
        String password
) {
}
