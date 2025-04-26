package com.slowdive.service;

import com.slowdive.domain.entity.GenreEntity;
import com.slowdive.repository.GenreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    public Page<String> getAllGenres(Pageable pageable) {
        List<String> genreNames = genreRepository.findAll(pageable).stream()
                .map(GenreEntity::getName)
                .toList();

        return new PageImpl<>(genreNames, pageable, genreNames.size());
    }
}
