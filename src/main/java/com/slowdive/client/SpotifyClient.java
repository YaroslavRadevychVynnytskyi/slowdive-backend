package com.slowdive.client;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.slowdive.domain.dto.spotify.SpotifySearchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.Base64;

@Component
@RequiredArgsConstructor
public class SpotifyClient {

    private static final String GRANT_TYPE = "client_credentials";

    @Value("${spotify.client.id}")
    private String clientId;

    @Value("${spotify.client.secret}")
    private String clientSecret;

    @Value("${spotify.api.url}")
    private String apiUrl;

    @Value("${spotify.auth.url}")
    private String authUrl;

    @Value("${spotify.response-limit}")
    private Integer responseLimit;

    private final RestClient restClient;

    private String accessToken;
    private Instant tokenExpiration;

    public SpotifySearchResponse search(String query, String type) {
        ensureValidToken();
        return restClient.get()
                .uri(String.format("%s/search?q=%s&type=%s&limit=%s", apiUrl, query, type, responseLimit))
                .header("Authorization", "Bearer " + accessToken)
                .retrieve()
                .body(SpotifySearchResponse.class);
    }

    private synchronized void ensureValidToken() {
        if (accessToken == null || tokenExpiration == null ||
            Instant.now().plusSeconds(60).isAfter(tokenExpiration)) {
            refreshToken();
        }
    }

    private void refreshToken() {
        SpotifyAuthResponse authResponse = authorize();
        this.accessToken = authResponse.accessToken();
        this.tokenExpiration = Instant.now().plusSeconds(authResponse.expiresIn() - 5);
    }

    public SpotifyAuthResponse authorize() {
        String credentials = clientId + ":" + clientSecret;
        String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes());

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.set("Authorization", "Basic " + encodedCredentials);

        String body = "grant_type=" + GRANT_TYPE;

        ResponseEntity<SpotifyAuthResponse> response = restClient.post()
                .uri(authUrl)
                .header("Content-Type", MediaType.APPLICATION_FORM_URLENCODED_VALUE)
                .header("Authorization", "Basic " + encodedCredentials)
                .body(body)
                .retrieve()
                .toEntity(SpotifyAuthResponse.class);

        return response.getBody();
    }

    public record SpotifyAuthResponse(
            @JsonProperty("access_token")
            String accessToken,
            @JsonProperty("token_type")
            String tokenType,
            @JsonProperty("expires_in")
            int expiresIn) {}
}
