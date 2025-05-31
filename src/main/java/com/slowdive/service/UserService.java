package com.slowdive.service;

import com.slowdive.domain.dto.repository.ImageDto;
import com.slowdive.domain.dto.request.RegisterUserRequest;
import com.slowdive.domain.dto.response.RegisterUserResponse;
import com.slowdive.domain.dto.response.UserProfileResponse;
import com.slowdive.domain.entity.ArtistEntity;
import com.slowdive.domain.entity.GenreEntity;
import com.slowdive.domain.entity.ImageEntity;
import com.slowdive.domain.entity.UserEntity;
import com.slowdive.domain.enums.Role;
import com.slowdive.domain.exception.ErrorCode;
import com.slowdive.domain.exception.LocalException;
import com.slowdive.mapper.UserMapper;
import com.slowdive.repository.ArtistRepository;
import com.slowdive.repository.GenreRepository;
import com.slowdive.repository.ImageRepository;
import com.slowdive.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService extends BaseUserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final GenreRepository genreRepository;
    private final ImageRepository imageRepository;
    private final ArtistRepository artistRepository;

    public RegisterUserResponse create(RegisterUserRequest request) {
        validateExistingUsernameOrPassword(request.username(), request.email());

        UserEntity user = userMapper.createUserRequestToUser(request, passwordEncoder.encode(request.password()), Role.USER);
        userRepository.save(user);
        return userMapper.userToCreateUserResponse(user);
    }

    public UserProfileResponse getUserProfileInfo(UUID userId) {
        UserEntity user = getUserById(userId);

        return userMapper.userToUserProfileResponse(user);
    }

    public UserProfileResponse addNewFavouriteArtist(UUID userId, UUID artistId) {
        UserEntity user = getUserById(userId);

        List<ArtistEntity> existingFavouriteArtists = user.getFavouriteArtists();
        ArtistEntity artist = artistRepository.findById(artistId).orElseThrow(() ->
                new LocalException(ErrorCode.RECORD_NOT_FOUND));

        validateExistingFavouriteArtist(existingFavouriteArtists, artist);
        existingFavouriteArtists.add(artist);

        return userMapper.userToUserProfileResponse(userRepository.save(user));
    }

    public UserProfileResponse addNewFavouriteGenre(UUID userId, String genreName) {
        UserEntity user = getUserById(userId);

        List<GenreEntity> existingFavouriteGenres = user.getFavouriteGenres();
        GenreEntity newFavouriteGenre = genreRepository.findByName(genreName).orElseThrow(() ->
                new LocalException(ErrorCode.NON_EXISTING_GENRE));

        validateExistingFavouriteGenres(existingFavouriteGenres, newFavouriteGenre);

        existingFavouriteGenres.add(newFavouriteGenre);
        return userMapper.userToUserProfileResponse(userRepository.save(user));
    }

    public UserProfileResponse removeArtistFromFavourites(UUID userId, UUID artistId) {
        UserEntity user = getUserById(userId);

        List<ArtistEntity> favouriteArtists = user.getFavouriteArtists();
        ArtistEntity artistToRemove = artistRepository.findById(artistId)
                .orElseThrow(() -> new LocalException(ErrorCode.RECORD_NOT_FOUND));

        favouriteArtists.remove(artistToRemove);
        return userMapper.userToUserProfileResponse(userRepository.save(user));
    }

    public UserProfileResponse removeGenreFromFavourites(UUID userId, String genreName) {
        UserEntity user = getUserById(userId);

        List<GenreEntity> existingFavouriteGenres = user.getFavouriteGenres();
        GenreEntity genreToRemove = genreRepository.findByName(genreName).orElseThrow(() ->
                new LocalException(ErrorCode.NON_EXISTING_GENRE));

        existingFavouriteGenres.remove(genreToRemove);

        return userMapper.userToUserProfileResponse(userRepository.save(user));
    }

    @Transactional
    public boolean updateAvatar(UUID userId, MultipartFile avatarFile) {
        validateFileInput(avatarFile);
        validateImageFileType(avatarFile);

        try {
            imageRepository.deleteByUserId(userId);
            ImageEntity avatar = new ImageEntity();

            avatar.setUserId(userId);
            avatar.setContent(avatarFile.getBytes());
            avatar.setMimeType(avatarFile.getContentType());
            avatar.setFileName(avatarFile.getOriginalFilename());
            avatar.setFileSize(avatarFile.getSize());

            imageRepository.saveImage(avatar, userId);

            return true;
        } catch (IOException e) {
            log.error("Failed to process avatar file", e);
            throw new LocalException(ErrorCode.BAD_REQUEST);
        }
    }

    public ImageDto getAvatarByUserId(UUID userId) {
        Object[] avatar = (Object[]) imageRepository.findImageByUserId(userId);
        if (avatar == null) {
            return null;
        }

        return new ImageDto(
                (byte[]) avatar[0],
                (String) avatar[1],
                (String) avatar[2],
                (Long) avatar[3]
        );
    }

    private UserEntity getUserById(UUID userId) {
        return userRepository.findById(userId).orElseThrow(() ->
                new LocalException(ErrorCode.RECORD_NOT_FOUND));
    }

    private void validateExistingFavouriteArtist(List<ArtistEntity> existingFavouriteArtists, ArtistEntity newFavouriteArtist) {
        if (existingFavouriteArtists.contains(newFavouriteArtist)) {
            throw new LocalException(ErrorCode.EXISTING_FAVOURITE_ARTIST);
        }
    }

    private void validateExistingFavouriteGenres(List<GenreEntity> existingFavouriteGenres, GenreEntity newFavouriteGenre) {
        if (existingFavouriteGenres.contains(newFavouriteGenre)) {
            throw new LocalException(ErrorCode.EXISTING_FAVOURITE_GENRE);
        }
    }

    private void validateExistingUsernameOrPassword(String username, String email) {
        if (userRepository.countByUsernameOrEmail(username, email) > 0) {
            throw new LocalException(ErrorCode.EXISTING_USERNAME_OR_EMAIL);
        }
    }
}
