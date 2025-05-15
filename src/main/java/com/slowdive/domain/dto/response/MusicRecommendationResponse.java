package com.slowdive.domain.dto.response;

import java.util.List;
import java.util.Map;

public record MusicRecommendationResponse(Map<String, List<String>> tracks) {
}
