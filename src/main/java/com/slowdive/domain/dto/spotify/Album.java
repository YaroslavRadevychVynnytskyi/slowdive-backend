package com.slowdive.domain.dto.spotify;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Album {
    private String albumType;
    private List<Artist> artists;
    private List<String> availableMarkets;
    private Map<String, String> externalUrls;
    private String href;
    private String id;
    private List<Image> images;
    private boolean isPlayable;
    private String name;
    private String releaseDate;
    private String releaseDatePrecision;
    private int totalTracks;
    private String type;
    private String uri;
}
