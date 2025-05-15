package com.slowdive.domain.dto.spotify;

import lombok.Data;

import java.util.List;

@Data
public class TracksResponse {
    private String href;
    private int limit;
    private String next;
    private int offset;
    private String previous;
    private int total;
    private List<Track> items;
}
