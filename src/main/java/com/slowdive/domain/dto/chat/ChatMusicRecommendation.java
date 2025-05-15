package com.slowdive.domain.dto.chat;

import java.util.List;
import java.util.Map;

public record ChatMusicRecommendation(Map<String, List<String>> songNamesByMood) {
}
