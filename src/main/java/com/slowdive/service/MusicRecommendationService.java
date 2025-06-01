package com.slowdive.service;

import com.slowdive.client.SpotifyClient;
import com.slowdive.constant.RecommendationConstants;
import com.slowdive.domain.dto.chat.ChatMusicRecommendation;
import com.slowdive.domain.dto.payload.UserPayload;
import com.slowdive.domain.dto.request.MusicRecommendationRequest;
import com.slowdive.domain.dto.response.MusicRecommendationResponse;
import com.slowdive.domain.dto.response.UserProfileResponse;
import com.slowdive.domain.dto.spotify.Track;
import com.slowdive.domain.exception.ErrorCode;
import com.slowdive.domain.exception.LocalException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

@Slf4j
@Service
@RequiredArgsConstructor
public class MusicRecommendationService {

    private static final int MAX_RECOMMENDATION_HISTORY_LENGTH = 3000;

    private final SpotifyClient spotifyClient;
    private final UserService userService;
    private final ChatModel chatModel;
    private final ExecutorService executorService;

    @Value("classpath:/prompts/music-recommendation.st")
    private Resource musicRecommendationPrompt;

    private final StringBuilder recommendationHistory = new StringBuilder();

    public MusicRecommendationResponse getMusicRecommendation(UserPayload userPayload, MusicRecommendationRequest request) {
        var userInfo = userService.getUserProfileInfo(userPayload.getId());

        ChatMusicRecommendation musicRecommendation = getAIMusicRecommendation(userInfo, request);
        Map<String, List<String>> songIdsByMood = getTrackSpotifyIds(musicRecommendation.songNamesByMood());

        return new MusicRecommendationResponse(songIdsByMood);
    }

    public ChatMusicRecommendation getAIMusicRecommendation(UserProfileResponse userInfo, MusicRecommendationRequest request) {
        var outputConverter = new BeanOutputConverter<>(ChatMusicRecommendation.class);

        PromptTemplate promptTemplate = new PromptTemplate(musicRecommendationPrompt);
        Prompt prompt = promptTemplate.create(Map.of(
                RecommendationConstants.STEPS_COUNT, request.steps(),
                RecommendationConstants.HEART_RATE, request.heartRate(),
                RecommendationConstants.OXYGEN_SATURATION, request.oxygenSaturation(),
                RecommendationConstants.FAVOURITE_ARTISTS, String.join(", ", userInfo.favouriteArtists()),
                RecommendationConstants.FAVOURITE_GENRES, String.join(", ", userInfo.favouriteGenres()),
                RecommendationConstants.PREVIOUS_RECOMMENDATION, recommendationHistory.toString(),
                RecommendationConstants.FORMAT, outputConverter.getFormat()
        ));

        Generation generation = chatModel.call(prompt).getResult();
        String rawResult = generation.getOutput().getText();
        log.debug("Received music recommendation from AI: {} for user: {}", rawResult, userInfo.username());
        updateRecommendationHistory(rawResult);
        return outputConverter.convert(rawResult);
    }

    public Map<String, List<String>> getTrackSpotifyIds(Map<String, List<String>> musicRecommendationMap) {
        Map<String, List<String>> songIdsByMood = new HashMap<>();
        List<CompletableFuture<Void>> allFutures = new ArrayList<>();

        musicRecommendationMap.forEach((mood, trackNames) -> {
            songIdsByMood.put(mood, Collections.synchronizedList(new ArrayList<>()));
            for (String trackName : trackNames) {
                CompletableFuture<Void> future = CompletableFuture
                        .supplyAsync(() -> searchTrack(trackName), executorService)
                        .thenAccept(trackId -> songIdsByMood.get(mood).add(trackId))
                        .exceptionally(e -> {
                            log.error("Error searching for track: {}", trackName, e);
                            return null;
                        });
                allFutures.add(future);
            }
        });
        CompletableFuture.allOf(allFutures.toArray(new CompletableFuture[0])).join();
        return songIdsByMood;
    }

    private String searchTrack(String trackName) {
        try {
            return spotifyClient.search(trackName, "track")
                    .tracks()
                    .getItems()
                    .stream()
                    .filter(Objects::nonNull)
                    .max(Comparator.comparing(Track::getPopularity))
                    .orElseThrow(() -> new LocalException(ErrorCode.TRACK_SEARCH_ERROR))
                    .getId();
        } catch (Exception e) {
            log.error("Error searching for track: {}", trackName, e);
            throw new LocalException(ErrorCode.TRACK_SEARCH_ERROR);
        }
    }

    private void updateRecommendationHistory(String newRecommendation) {
        recommendationHistory.append("\n").append(newRecommendation);
        if (recommendationHistory.length() > MAX_RECOMMENDATION_HISTORY_LENGTH * 2) {
            recommendationHistory.delete(0, recommendationHistory.length() - MAX_RECOMMENDATION_HISTORY_LENGTH);
        }
    }

}
