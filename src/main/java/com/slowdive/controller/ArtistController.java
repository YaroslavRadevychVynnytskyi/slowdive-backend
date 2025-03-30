package com.slowdive.controller;

import com.slowdive.constant.AppRoute;
import com.slowdive.domain.dto.response.ArtistResponse;
import com.slowdive.service.ArtistService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppRoute.ARTISTS)
@RequiredArgsConstructor
public class ArtistController {

    private final ArtistService artistService;

    @Operation(summary = "Retrieve all Artists")
    @GetMapping
    @PreAuthorize("hasRole('ROLE_USER')")
    public Page<ArtistResponse> getAllArtists(Pageable pageable) {
        return artistService.getAllArtists(pageable);
    }

}
