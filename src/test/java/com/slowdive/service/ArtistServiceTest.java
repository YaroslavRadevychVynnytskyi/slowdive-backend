package com.slowdive.service;

import com.slowdive.domain.dto.response.ArtistResponse;
import com.slowdive.domain.entity.ArtistEntity;
import com.slowdive.domain.entity.GenreEntity;
import com.slowdive.mapper.ArtistMapper;
import com.slowdive.repository.ArtistRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArtistServiceTest {

    @Mock
    private ArtistRepository artistRepository;

    @Mock
    private ArtistMapper artistMapper;

    @InjectMocks
    private ArtistService artistService;

    private List<ArtistEntity> artistEntities;
    private List<ArtistResponse> artistResponses;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        pageable = PageRequest.of(0, 10);

        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        GenreEntity rock = new GenreEntity();
        rock.setName("Rock");
        
        GenreEntity indie = new GenreEntity();
        indie.setName("Indie");

        ArtistEntity artist1 = new ArtistEntity();
        artist1.setId(id1);
        artist1.setName("Slowdive");
        artist1.setSpotifyId("spotify-id-1");
        artist1.setDeezerId("deezer-id-1");
        artist1.setGenres(List.of(rock, indie));
        
        ArtistEntity artist2 = new ArtistEntity();
        artist2.setId(id2);
        artist2.setName("My Bloody Valentine");
        artist2.setSpotifyId("spotify-id-2");
        artist2.setDeezerId("deezer-id-2");
        artist2.setGenres(List.of(rock));
        
        artistEntities = List.of(artist1, artist2);

        artistResponses = List.of(
            new ArtistResponse(id1, "Slowdive", "spotify-id-1", "deezer-id-1", List.of("Rock", "Indie")),
            new ArtistResponse(id2, "My Bloody Valentine", "spotify-id-2", "deezer-id-2", List.of("Rock"))
        );
    }

    @Test
    void getAllArtists_ShouldReturnPageOfArtistResponses() {
        Page<ArtistEntity> artistPage = new PageImpl<>(artistEntities, pageable, artistEntities.size());
        
        when(artistRepository.findAll(pageable)).thenReturn(artistPage);
        when(artistMapper.toArtistResponse(artistEntities.get(0))).thenReturn(artistResponses.get(0));
        when(artistMapper.toArtistResponse(artistEntities.get(1))).thenReturn(artistResponses.get(1));

        Page<ArtistResponse> result = artistService.getAllArtists(pageable);

        assertNotNull(result);
        assertEquals(2, result.getTotalElements());
        assertEquals(artistResponses, result.getContent());

        verify(artistRepository, times(1)).findAll(pageable);
        verify(artistMapper, times(2)).toArtistResponse(any(ArtistEntity.class));
    }

    @Test
    void getAllArtists_EmptyList_ShouldReturnEmptyPage() {
        List<ArtistEntity> emptyArtistList = new ArrayList<>();
        Page<ArtistEntity> emptyPage = new PageImpl<>(emptyArtistList, pageable, 0);
        
        when(artistRepository.findAll(pageable)).thenReturn(emptyPage);

        Page<ArtistResponse> result = artistService.getAllArtists(pageable);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getContent().size());

        verify(artistRepository, times(1)).findAll(pageable);
        verify(artistMapper, never()).toArtistResponse(any(ArtistEntity.class));
    }
}