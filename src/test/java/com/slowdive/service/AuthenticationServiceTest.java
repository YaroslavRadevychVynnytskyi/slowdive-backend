package com.slowdive.service;

import com.slowdive.domain.dto.request.AuthenticationUserRequest;
import com.slowdive.domain.dto.response.AuthenticationUserResponse;
import com.slowdive.domain.exception.ErrorCode;
import com.slowdive.domain.exception.LocalException;
import com.slowdive.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthenticationService authenticationService;

    private AuthenticationUserRequest validRequest;
    private String validUsername;
    private String validPassword;
    private String validToken;

    @BeforeEach
    void setUp() {
        validUsername = "testuser";
        validPassword = "password123";
        validToken = "valid.jwt.token";
        validRequest = new AuthenticationUserRequest(validUsername, validPassword);
    }

    @Test
    void authenticate_ValidCredentials_ShouldReturnTokenResponse() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getName()).thenReturn(validUsername);
        when(jwtUtil.generateToken(validUsername)).thenReturn(validToken);

        AuthenticationUserResponse response = authenticationService.authenticate(validRequest);

        assertNotNull(response);
        assertEquals(validToken, response.accessToken());
        assertEquals(validUsername, response.username());

        verify(authenticationManager).authenticate(
                argThat(auth -> 
                        auth.getPrincipal().equals(validUsername) && 
                        auth.getCredentials().equals(validPassword)
                )
        );
        verify(jwtUtil).generateToken(validUsername);
    }

    @Test
    void authenticate_InvalidCredentials_ShouldThrowException() {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        LocalException exception = assertThrows(LocalException.class, 
                () -> authenticationService.authenticate(validRequest));

        assertEquals(ErrorCode.BAD_CREDENTIALS, exception.getMessageKey());
        
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    void authenticate_NullUsername_ShouldThrowException() {
        AuthenticationUserRequest requestWithNullUsername = new AuthenticationUserRequest(null, validPassword);
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new IllegalArgumentException("Username cannot be null"));

        LocalException exception = assertThrows(LocalException.class, 
                () -> authenticationService.authenticate(requestWithNullUsername));

        assertEquals(ErrorCode.BAD_CREDENTIALS, exception.getMessageKey());
        
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil, never()).generateToken(anyString());
    }

    @Test
    void authenticate_EmptyPassword_ShouldThrowException() {
        AuthenticationUserRequest requestWithEmptyPassword = new AuthenticationUserRequest(validUsername, "");
        
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Empty password"));

        LocalException exception = assertThrows(LocalException.class, 
                () -> authenticationService.authenticate(requestWithEmptyPassword));

        assertEquals(ErrorCode.BAD_CREDENTIALS, exception.getMessageKey());
        
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil, never()).generateToken(anyString());
    }
}