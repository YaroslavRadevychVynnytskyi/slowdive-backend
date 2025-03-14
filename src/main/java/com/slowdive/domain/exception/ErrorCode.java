package com.slowdive.domain.exception;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ErrorCode {

    public static final String INVALID_TOKEN = "invalid_token";
    public static final String AUTHENTICATION_ERROR = "authentication_error";
    public static final String BAD_CREDENTIALS = "bad_credentials";
    public static final String EXISTING_USERNAME_OR_EMAIL = "existing_username_or_email";
    public static final String VALIDATION_ERROR = "validation_error";
}
