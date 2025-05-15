package com.slowdive.domain.dto.spotify;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Data;

import java.util.Map;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class Artist {
    private Map<String, String> externalUrls;
    private String href;
    private String id;
    private String name;
    private String type;
    private String uri;
}
