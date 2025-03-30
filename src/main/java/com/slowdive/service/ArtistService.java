package com.slowdive.service;

import com.slowdive.domain.dto.response.ArtistResponse;
import com.slowdive.mapper.ArtistMapper;
import com.slowdive.repository.ArtistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ArtistService {

    private final ArtistRepository artistRepository;
    private final ArtistMapper artistMapper;

    public Page<ArtistResponse> getAllArtists(Pageable pageable) {
        List<ArtistResponse> artists = artistRepository.findAll(pageable)
                .map(artistMapper::toArtistResponse)
                .toList();

        return new PageImpl<>(artists, pageable, artists.size());
    }
}
