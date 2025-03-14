package com.slowdive.mapper;

import com.slowdive.domain.dto.request.RegisterUserRequest;
import com.slowdive.domain.dto.response.RegisterUserResponse;
import com.slowdive.domain.entity.UserEntity;
import com.slowdive.domain.enums.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface UserMapper {

    @Mapping(target = "password", source = "encodedPassword")
    UserEntity createUserRequestToUser(RegisterUserRequest request, String encodedPassword, Role role);

    RegisterUserResponse userToCreateUserResponse(UserEntity user);
}
