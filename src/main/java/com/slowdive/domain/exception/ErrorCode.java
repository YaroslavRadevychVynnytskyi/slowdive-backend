package com.slowdive.domain.exception;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ErrorCode {

    public static final String BAD_REQUEST = "bad_request";
    public static final String INVALID_TOKEN = "invalid_token";
    public static final String AUTHENTICATION_ERROR = "authentication_error";
    public static final String BAD_CREDENTIALS = "bad_credentials";
    public static final String EXISTING_USERNAME_OR_EMAIL = "existing_username_or_email";
    public static final String VALIDATION_ERROR = "validation_error";
    public static final String RECORD_NOT_FOUND = "record_not_found";
    public static final String EXISTING_FAVOURITE_GENRE = "existing_favourite_genre";
    public static final String EXISTING_FAVOURITE_ARTIST = "existing_favourite_artists";
    public static final String NON_EXISTING_GENRE = "non_existing_genre";
    public static final String FILE_TOO_LARGE = "file_too_large";
    public static final String TRACK_SEARCH_ERROR = "track_search_error";
}
