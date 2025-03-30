package com.slowdive.controller;

import com.slowdive.constant.AppRoute;
import com.slowdive.domain.dto.payload.UserPayload;
import com.slowdive.domain.dto.repository.ImageDto;
import com.slowdive.domain.dto.request.GenreOperationRequest;
import com.slowdive.domain.dto.response.UserProfileResponse;
import com.slowdive.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping(AppRoute.USER)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "Retrieves user profile data")
    @GetMapping("/profile")
    @PreAuthorize("hasRole('ROLE_USER')")
    public UserProfileResponse getUserProfileInfo(UserPayload userPayload) {
        return userService.getUserProfileInfo(userPayload.getId());
    }

    @Operation(summary = "Add artists to favourites")
    @PostMapping("/profile/add-artist/{artistId}")
    @PreAuthorize("hasRole('ROLE_USER')")
    public UserProfileResponse addNewFavouriteArtist(UserPayload userPayload,
                                                     @PathVariable UUID artistId) {
        return userService.addNewFavouriteArtist(userPayload.getId(), artistId);
    }

    @Operation(summary = "Add genre to favourites")
    @PostMapping("/profile/add-genre")
    @PreAuthorize("hasRole('ROLE_USER')")
    public UserProfileResponse addNewFavouriteGenre(UserPayload userPayload,
                                                      @RequestBody GenreOperationRequest request) {
        return userService.addNewFavouriteGenre(userPayload.getId(), request.genre());
    }

    @Operation(summary = "Remove artist from favourites")
    @DeleteMapping("/profile/remove-artist/{artistId}")
    @PreAuthorize("hasRole('ROLE_USER')")
    public UserProfileResponse removeArtistFromFavourites(UserPayload userPayload,
                                                          @PathVariable UUID artistId) {
        return userService.removeArtistFromFavourites(userPayload.getId(), artistId);
    }

    @Operation(summary = "Remove genre from favourites")
    @DeleteMapping("/profile/remove-genre")
    @PreAuthorize("hasRole('ROLE_USER')")
    public UserProfileResponse removeGenreFromFavourites(UserPayload userPayload,
                                                         @RequestBody GenreOperationRequest request) {
        return userService.removeGenreFromFavourites(userPayload.getId(), request.genre());
    }

    @Operation(summary = "Update avatar")
    @PostMapping("/profile/update-avatar")
    @PreAuthorize("hasRole('ROLE_USER')")
    public ResponseEntity<String> updateAvatar(UserPayload userPayload,
                                              @RequestPart("avatarFile") MultipartFile avatarFile) {
        boolean success = userService.updateAvatar(userPayload.getId(), avatarFile);
        return success ? ResponseEntity.ok("Avatar updated successfully")
                : ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to update avatar");
    }

    @Operation(summary = "Get user's avatar")
    @GetMapping("/profile/avatar")
    public ResponseEntity<?> getAvatar(UserPayload userPayload) {
        ImageDto avatar = userService.getAvatarByUserId(userPayload.getId());
        if (avatar == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("No avatar found for user with ID: " + userPayload.getId());
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(avatar.getMimeType()))
                .contentLength(avatar.getFileSize())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "inline; filename=\"" + avatar.getFileName() + "\"")
                .body(new ByteArrayResource(avatar.getContent()));
    }

}
