package com.slowdive.controller;

import com.slowdive.constant.AppRoute;
import com.slowdive.service.GenreService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppRoute.GENRE)
@RequiredArgsConstructor
public class GenreController {

    private final GenreService genreService;

    @Operation(summary = "Retrieve all genres")
    @GetMapping
    @PreAuthorize("hasRole('ROLE_USER')")
    public Page<String> getAllGenres(Pageable pageable) {
        return genreService.getAllGenres(pageable);
    }
}
