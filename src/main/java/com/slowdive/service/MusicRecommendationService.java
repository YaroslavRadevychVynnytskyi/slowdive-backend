package com.slowdive.service;

import com.slowdive.client.SpotifyClient;
import com.slowdive.constant.RecommendationConstants;
import com.slowdive.domain.dto.chat.ChatMusicRecommendation;
import com.slowdive.domain.dto.payload.UserPayload;
import com.slowdive.domain.dto.request.MusicRecommendationRequest;
import com.slowdive.domain.dto.response.MusicRecommendationResponse;
import com.slowdive.domain.dto.response.UserProfileResponse;
import com.slowdive.domain.exception.ErrorCode;
import com.slowdive.domain.exception.LocalException;
import jakarta.annotation.PreDestroy;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class MusicRecommendationService {

    private final SpotifyClient spotifyClient;
    private final UserService userService;
    private final ChatModel chatModel;
    private final ExecutorService executorService = new ThreadPoolExecutor(
            3,
            5,
            60, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(10),
            new ThreadPoolExecutor.CallerRunsPolicy()
    );

    @Value("classpath:/prompts/music-recommendation.st")
    private Resource musicRecommendationPrompt;

    public MusicRecommendationResponse getMusicRecommendation(UserPayload userPayload, MusicRecommendationRequest request) {
        var userInfo = userService.getUserProfileInfo(userPayload.getId());

        ChatMusicRecommendation musicRecommendation = getAIMusicRecommendation(userInfo, request);
        Map<String, List<String>> songIdsByMood = getTrackSpotifyIds(musicRecommendation.songNamesByMood());

        return new MusicRecommendationResponse(songIdsByMood);
    }

    private ChatMusicRecommendation getAIMusicRecommendation(UserProfileResponse userInfo, MusicRecommendationRequest request) {
        var outputConverter = new BeanOutputConverter<>(ChatMusicRecommendation.class);

        PromptTemplate promptTemplate = new PromptTemplate(musicRecommendationPrompt);
        Prompt prompt = promptTemplate.create(Map.of(
                RecommendationConstants.STEPS_COUNT, request.steps(),
                RecommendationConstants.HEART_RATE, request.heartRate(),
                RecommendationConstants.OXYGEN_SATURATION, request.oxygenSaturation(),
                RecommendationConstants.FAVOURITE_ARTISTS, userInfo.favouriteArtists(),
                RecommendationConstants.FAVOURITE_GENRES, userInfo.favouriteGenres(),
                RecommendationConstants.FORMAT, outputConverter.getFormat()
        ));

        Generation generation = chatModel.call(prompt).getResult();
        String rawResult = generation.getOutput().getText();
        log.debug("Received music recommendation from AI: {} for user: {}", rawResult, userInfo.username());
        return outputConverter.convert(rawResult);
    }

    private Map<String, List<String>> getTrackSpotifyIds(Map<String, List<String>> musicRecommendationMap) {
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
        CompletableFuture.allOf(allFutures.toArray(new CompletableFuture[0]))
                .join();
        return songIdsByMood;
    }

    private String searchTrack(String trackName) {
        try {
            return spotifyClient.search(trackName, "track").tracks().getItems().getFirst().getId();
        } catch (Exception e) {
            log.error("Error searching for track: {}", trackName, e);
            throw new LocalException(ErrorCode.TRACK_SEARCH_ERROR);
        }
    }

    @PreDestroy
    public void shutdown() {
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
