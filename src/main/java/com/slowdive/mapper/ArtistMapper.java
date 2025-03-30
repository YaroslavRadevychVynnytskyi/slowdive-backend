package com.slowdive.mapper;

import com.slowdive.domain.dto.response.ArtistResponse;
import com.slowdive.domain.entity.ArtistEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.function.Function;

@Mapper
public interface ArtistMapper {

    @Mapping(target = "artistId", source = "id")
    @Mapping(target = "genres", expression = "java(extractField(artistEntity.getGenres(), e -> e.getName()))")
    ArtistResponse toArtistResponse(ArtistEntity artistEntity);

    default <T> List<String> extractField(List<T> entities, Function<T, String> fieldResolver) {
        return entities.stream()
                .map(fieldResolver)
                .toList();

    }
}
