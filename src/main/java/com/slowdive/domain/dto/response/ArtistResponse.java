package com.slowdive.domain.dto.response;

import java.util.List;
import java.util.UUID;

public record ArtistResponse(
        UUID artistId,
        String name,
        String spotifyId,
        String deezerId,
        List<String> genres
) {
}
