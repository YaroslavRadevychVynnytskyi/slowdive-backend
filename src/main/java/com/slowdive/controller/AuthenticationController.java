package com.slowdive.controller;

import com.slowdive.constant.AppRoute;
import com.slowdive.domain.dto.request.AuthenticationUserRequest;
import com.slowdive.domain.dto.request.RegisterUserRequest;
import com.slowdive.domain.dto.response.AuthenticationUserResponse;
import com.slowdive.domain.dto.response.RegisterUserResponse;
import com.slowdive.service.AuthenticationService;
import com.slowdive.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppRoute.AUTHENTICATION)
@Tag(name = "Authentication", description = "Authentication operations")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserService userService;

    @Operation(summary = "Register user")
    @PostMapping("/register")
    public RegisterUserResponse registerUser(@RequestBody @Valid RegisterUserRequest request) {
        return userService.create(request);
    }

    @Operation(summary = "Authenticate user")
    @PostMapping("/authenticate")
    public AuthenticationUserResponse authenticate(@RequestBody @Valid AuthenticationUserRequest request) {
        return authenticationService.authenticate(request);
    }
}
