package com.slowdive.service;

import com.slowdive.domain.dto.request.RegisterUserRequest;
import com.slowdive.domain.dto.response.RegisterUserResponse;
import com.slowdive.domain.entity.UserEntity;
import com.slowdive.domain.enums.Role;
import com.slowdive.domain.exception.ErrorCode;
import com.slowdive.domain.exception.LocalException;
import com.slowdive.mapper.UserMapper;
import com.slowdive.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public RegisterUserResponse create(RegisterUserRequest request) {
        validateExistingUsernameOrPassword(request.username(), request.email());

        UserEntity user = userMapper.createUserRequestToUser(request, passwordEncoder.encode(request.password()), Role.USER);
        userRepository.save(user);
        return userMapper.userToCreateUserResponse(user);
    }

    private void validateExistingUsernameOrPassword(String username, String email) {
        if (userRepository.countByUsernameOrEmail(username, email) > 0) {
            throw new LocalException(ErrorCode.EXISTING_USERNAME_OR_EMAIL);
        }
    }
}
