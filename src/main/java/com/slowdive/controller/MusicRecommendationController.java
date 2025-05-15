package com.slowdive.controller;

import com.slowdive.constant.AppRoute;
import com.slowdive.domain.dto.payload.UserPayload;
import com.slowdive.domain.dto.request.MusicRecommendationRequest;
import com.slowdive.domain.dto.response.MusicRecommendationResponse;
import com.slowdive.service.MusicRecommendationService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppRoute.RECOMMENDATION)
@RequiredArgsConstructor
public class MusicRecommendationController {

    private final MusicRecommendationService musicRecommendationService;

    @Operation(summary = "Get recommended tracks based on user's bio data")
    @GetMapping
    @PreAuthorize("hasRole('ROLE_USER')")
    public MusicRecommendationResponse getMusicRecommendation(@ParameterObject MusicRecommendationRequest request,
                                                              UserPayload userPayload) {
        return musicRecommendationService.getMusicRecommendation(userPayload, request);
    }

}
