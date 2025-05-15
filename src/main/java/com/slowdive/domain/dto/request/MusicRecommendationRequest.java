package com.slowdive.domain.dto.request;

public record MusicRecommendationRequest(
        Long steps,
        Long heartRate,
        Double oxygenSaturation
) {
}
