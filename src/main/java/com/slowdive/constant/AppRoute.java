package com.slowdive.constant;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class AppRoute {

    private static final String API_V1 = "/api/v1";

    public static final String USER = API_V1 + "/users";
    public static final String AUTHENTICATION = API_V1 + "/auth";
    public static final String GENRE = API_V1 + "/genres";
    public static final String ARTISTS = API_V1 + "/artists";
    public static final String RECOMMENDATION = API_V1 + "/music-recommendations";
}
