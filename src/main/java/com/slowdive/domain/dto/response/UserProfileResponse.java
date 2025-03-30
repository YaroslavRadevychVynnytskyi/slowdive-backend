package com.slowdive.domain.dto.response;

import java.util.List;

public record UserProfileResponse(
        String username,
        String email,
        List<String> favouriteGenres,
        List<String> favouriteArtists
) {
}
