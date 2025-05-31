package com.slowdive.service;

import com.slowdive.domain.entity.GenreEntity;
import com.slowdive.repository.GenreRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GenreServiceTest {

    @Mock
    private GenreRepository genreRepository;

    @InjectMocks
    private GenreService genreService;

    private List<GenreEntity> genreEntities;
    private List<String> genreNames;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        pageable = PageRequest.of(0, 10);

        GenreEntity rock = new GenreEntity();
        rock.setId(UUID.randomUUID());
        rock.setName("Rock");
        
        GenreEntity indie = new GenreEntity();
        indie.setId(UUID.randomUUID());
        indie.setName("Indie");
        
        GenreEntity electronic = new GenreEntity();
        electronic.setId(UUID.randomUUID());
        electronic.setName("Electronic");
        
        genreEntities = List.of(rock, indie, electronic);
        genreNames = List.of("Rock", "Indie", "Electronic");
    }

    @Test
    void getAllGenres_ShouldReturnPageOfGenreNames() {
        Page<GenreEntity> genrePage = new PageImpl<>(genreEntities, pageable, genreEntities.size());
        
        when(genreRepository.findAll(pageable)).thenReturn(genrePage);

        Page<String> result = genreService.getAllGenres(pageable);

        assertNotNull(result);
        assertEquals(3, result.getTotalElements());
        assertEquals(genreNames, result.getContent());

        verify(genreRepository, times(1)).findAll(pageable);
    }

    @Test
    void getAllGenres_EmptyList_ShouldReturnEmptyPage() {
        List<GenreEntity> emptyGenreList = new ArrayList<>();
        Page<GenreEntity> emptyPage = new PageImpl<>(emptyGenreList, pageable, 0);
        
        when(genreRepository.findAll(pageable)).thenReturn(emptyPage);

        Page<String> result = genreService.getAllGenres(pageable);

        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertEquals(0, result.getContent().size());

        verify(genreRepository, times(1)).findAll(pageable);
    }

    @Test
    void getAllGenres_VerifyCorrectExtraction() {
        GenreEntity rock = new GenreEntity();
        rock.setId(UUID.randomUUID());
        rock.setName("Rock");
        rock.setArtists(new ArrayList<>());

        GenreEntity pop = new GenreEntity();
        pop.setId(UUID.randomUUID());
        pop.setName("Pop");
        pop.setArtists(new ArrayList<>());
        
        List<GenreEntity> testGenres = List.of(rock, pop);
        List<String> expectedNames = List.of("Rock", "Pop");
        
        Page<GenreEntity> genrePage = new PageImpl<>(testGenres, pageable, testGenres.size());
        when(genreRepository.findAll(pageable)).thenReturn(genrePage);

        Page<String> result = genreService.getAllGenres(pageable);

        assertEquals(expectedNames, result.getContent());
        assertEquals(2, result.getTotalElements());
    }

    @Test
    void getAllGenres_VerifyPagination() {
        Pageable customPageable = PageRequest.of(1, 2);

        List<GenreEntity> allGenres = new ArrayList<>(genreEntities);

        GenreEntity jazz = new GenreEntity();
        jazz.setId(UUID.randomUUID());
        jazz.setName("Jazz");
        
        GenreEntity classical = new GenreEntity();
        classical.setId(UUID.randomUUID());
        classical.setName("Classical");
        
        allGenres.add(jazz);
        allGenres.add(classical);

        List<GenreEntity> pagedGenres = List.of(jazz, classical);
        Page<GenreEntity> genrePage = new PageImpl<>(pagedGenres, customPageable, allGenres.size());
        
        when(genreRepository.findAll(customPageable)).thenReturn(genrePage);

        Page<String> result = genreService.getAllGenres(customPageable);

        assertNotNull(result);
        assertEquals(List.of("Jazz", "Classical"), result.getContent());
        assertEquals(4, result.getTotalElements());
        assertEquals(1, result.getNumber());
        assertEquals(2, result.getSize());

        verify(genreRepository, times(1)).findAll(customPageable);
    }
}