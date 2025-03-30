package com.slowdive.mapper;

import com.slowdive.domain.dto.request.RegisterUserRequest;
import com.slowdive.domain.dto.response.RegisterUserResponse;
import com.slowdive.domain.dto.response.UserProfileResponse;
import com.slowdive.domain.entity.UserEntity;
import com.slowdive.domain.enums.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.function.Function;

@Mapper
public interface UserMapper {

    @Mapping(target = "password", source = "encodedPassword")
    UserEntity createUserRequestToUser(RegisterUserRequest request, String encodedPassword, Role role);

    RegisterUserResponse userToCreateUserResponse(UserEntity user);

    @Mapping(target = "favouriteGenres", expression = "java(extractField(user.getFavouriteGenres(), e -> e.getName()))")
    @Mapping(target = "favouriteArtists", expression = "java(extractField(user.getFavouriteArtists(), e -> e.getName()))")
    UserProfileResponse userToUserProfileResponse(UserEntity user);

    default <T> List<String> extractField(List<T> entities, Function<T, String> fieldResolver) {
        return entities.stream()
                .map(fieldResolver)
                .toList();

    }
}
