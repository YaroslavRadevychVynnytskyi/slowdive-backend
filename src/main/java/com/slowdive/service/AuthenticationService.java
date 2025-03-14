package com.slowdive.service;

import com.slowdive.domain.dto.request.AuthenticationUserRequest;
import com.slowdive.domain.dto.response.AuthenticationUserResponse;
import com.slowdive.domain.exception.ErrorCode;
import com.slowdive.domain.exception.LocalException;
import com.slowdive.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthenticationUserResponse authenticate(AuthenticationUserRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password())
            );
            String accessToken = jwtUtil.generateToken(authentication.getName());
            return new AuthenticationUserResponse(accessToken, authentication.getName());

        } catch (Exception e) {
            throw new LocalException(ErrorCode.BAD_CREDENTIALS, e);
        }
    }
}
