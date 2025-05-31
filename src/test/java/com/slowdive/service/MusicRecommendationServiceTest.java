package com.slowdive.service;

import com.slowdive.client.SpotifyClient;
import com.slowdive.domain.dto.chat.ChatMusicRecommendation;
import com.slowdive.domain.dto.payload.UserPayload;
import com.slowdive.domain.dto.request.MusicRecommendationRequest;
import com.slowdive.domain.dto.response.MusicRecommendationResponse;
import com.slowdive.domain.dto.response.UserProfileResponse;
import com.slowdive.domain.enums.Role;
import com.slowdive.domain.exception.ErrorCode;
import com.slowdive.domain.exception.LocalException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.core.io.Resource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MusicRecommendationServiceTest {

    @Mock
    private SpotifyClient spotifyClient;

    @Mock
    private UserService userService;

    @Mock
    private ChatModel chatModel;

    @Mock
    private ExecutorService executorService;

    @Mock
    private Resource musicRecommendationPrompt;

    @InjectMocks
    private MusicRecommendationService musicRecommendationService;

    private UserPayload userPayload;
    private MusicRecommendationRequest request;
    private UserProfileResponse userProfileResponse;
    private UUID userId;
    private ChatMusicRecommendation chatMusicRecommendation;
    private Map<String, List<String>> songIdsByMood;
    private MusicRecommendationService spyService;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        userPayload = new UserPayload(userId, "testuser", "test@example.com", Role.USER);
        
        request = new MusicRecommendationRequest(
            10000L,  // steps
            75L,     // heartRate
            98.5     // oxygenSaturation
        );

        userProfileResponse = new UserProfileResponse(
            "testuser",
            "test@example.com",
            List.of("Rock", "Jazz"),
            List.of("Artist1", "Artist2")
        );

        Map<String, List<String>> songNamesByMood = new HashMap<>();
        songNamesByMood.put("Happy", List.of("Song1", "Song2"));
        songNamesByMood.put("Calm", List.of("Song3", "Song4"));
        chatMusicRecommendation = new ChatMusicRecommendation(songNamesByMood);

        songIdsByMood = new HashMap<>();
        songIdsByMood.put("Happy", List.of("spotify-track-id-1", "spotify-track-id-2"));
        songIdsByMood.put("Calm", List.of("spotify-track-id-3", "spotify-track-id-4"));

        spyService = Mockito.spy(musicRecommendationService);
    }

    @Test
    void getMusicRecommendation_Success_ShouldReturnRecommendations() {
        when(userService.getUserProfileInfo(userId)).thenReturn(userProfileResponse);

        doReturn(chatMusicRecommendation).when(spyService).getAIMusicRecommendation(any(), any());
        doReturn(songIdsByMood).when(spyService).getTrackSpotifyIds(any());

        MusicRecommendationResponse result = spyService.getMusicRecommendation(userPayload, request);

        assertNotNull(result);
        assertNotNull(result.tracks());
        assertEquals(songIdsByMood, result.tracks());
        
        verify(userService).getUserProfileInfo(userId);
        verify(spyService).getAIMusicRecommendation(userProfileResponse, request);
        verify(spyService).getTrackSpotifyIds(chatMusicRecommendation.songNamesByMood());
    }

    @Test
    void getMusicRecommendation_UserNotFound_ShouldThrowException() {
        when(userService.getUserProfileInfo(userId)).thenThrow(new LocalException(ErrorCode.RECORD_NOT_FOUND));

        LocalException exception = assertThrows(LocalException.class,
            () -> spyService.getMusicRecommendation(userPayload, request));

        assertEquals(ErrorCode.RECORD_NOT_FOUND, exception.getMessageKey());

        verify(userService).getUserProfileInfo(userId);
        verify(spyService, never()).getAIMusicRecommendation(any(), any());
        verify(spyService, never()).getTrackSpotifyIds(any());
    }

    @Test
    void getMusicRecommendation_ShouldPassCorrectParameters() {
        when(userService.getUserProfileInfo(userId)).thenReturn(userProfileResponse);

        doReturn(chatMusicRecommendation).when(spyService).getAIMusicRecommendation(any(), any());
        doReturn(songIdsByMood).when(spyService).getTrackSpotifyIds(any());

        spyService.getMusicRecommendation(userPayload, request);

        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(userService).getUserProfileInfo(userIdCaptor.capture());
        assertEquals(userId, userIdCaptor.getValue());

        ArgumentCaptor<UserProfileResponse> userInfoCaptor = ArgumentCaptor.forClass(UserProfileResponse.class);
        ArgumentCaptor<MusicRecommendationRequest> requestCaptor = ArgumentCaptor.forClass(MusicRecommendationRequest.class);
        verify(spyService).getAIMusicRecommendation(userInfoCaptor.capture(), requestCaptor.capture());
        
        assertEquals(userProfileResponse, userInfoCaptor.getValue());
        assertEquals(request, requestCaptor.getValue());
        
        ArgumentCaptor<Map<String, List<String>>> songNamesCaptor = ArgumentCaptor.forClass(Map.class);
        verify(spyService).getTrackSpotifyIds(songNamesCaptor.capture());
        assertEquals(chatMusicRecommendation.songNamesByMood(), songNamesCaptor.getValue());
    }
} 