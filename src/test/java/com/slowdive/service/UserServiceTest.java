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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private GenreRepository genreRepository;

    @Mock
    private ImageRepository imageRepository;

    @Mock
    private ArtistRepository artistRepository;

    @InjectMocks
    private UserService userService;

    private RegisterUserRequest validRequest;
    private UserEntity userEntity;
    private RegisterUserResponse registerUserResponse;
    private UserProfileResponse userProfileResponse;
    private String encodedPassword;
    private UUID userId;
    private UUID artistId;
    private ArtistEntity artistEntity;
    private GenreEntity genreEntity;
    private String genreName;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        artistId = UUID.randomUUID();
        genreName = "Rock";

        validRequest = new RegisterUserRequest(
                "testuser",
                "test@example.com",
                "password123"
        );

        encodedPassword = "encodedPassword123";

        userEntity = new UserEntity();
        userEntity.setId(userId);
        userEntity.setUsername("testuser");
        userEntity.setEmail("test@example.com");
        userEntity.setPassword(encodedPassword);
        userEntity.setRole(Role.USER);
        userEntity.setFavouriteGenres(new ArrayList<>());
        userEntity.setFavouriteArtists(new ArrayList<>());

        artistEntity = new ArtistEntity();
        artistEntity.setId(artistId);
        artistEntity.setName("Test Artist");

        genreEntity = new GenreEntity();
        genreEntity.setId(UUID.randomUUID());
        genreEntity.setName(genreName);

        registerUserResponse = new RegisterUserResponse(
                userEntity.getId(),
                userEntity.getUsername(),
                userEntity.getEmail()
        );

        userProfileResponse = new UserProfileResponse(
                userEntity.getUsername(),
                userEntity.getEmail(),
                new ArrayList<>(),
                new ArrayList<>()
        );
    }

    @Test
    void create_ValidRequest_ShouldCreateUser() {
        when(userRepository.countByUsernameOrEmail(anyString(), anyString())).thenReturn(0);
        when(passwordEncoder.encode(anyString())).thenReturn(encodedPassword);
        when(userMapper.createUserRequestToUser(any(), anyString(), any())).thenReturn(userEntity);
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToCreateUserResponse(any(UserEntity.class))).thenReturn(registerUserResponse);

        RegisterUserResponse result = userService.create(validRequest);

        assertNotNull(result);
        assertEquals(registerUserResponse.id(), result.id());
        assertEquals(registerUserResponse.username(), result.username());
        assertEquals(registerUserResponse.email(), result.email());

        verify(userRepository).countByUsernameOrEmail(validRequest.username(), validRequest.email());
        verify(passwordEncoder).encode(validRequest.password());
        verify(userMapper).createUserRequestToUser(validRequest, encodedPassword, Role.USER);
        verify(userRepository).save(userEntity);
        verify(userMapper).userToCreateUserResponse(userEntity);
    }

    @Test
    void create_ExistingUsernameOrEmail_ShouldThrowException() {
        when(userRepository.countByUsernameOrEmail(anyString(), anyString())).thenReturn(1);

        LocalException exception = assertThrows(LocalException.class, () -> userService.create(validRequest));
        assertEquals(ErrorCode.EXISTING_USERNAME_OR_EMAIL, exception.getMessageKey());

        verify(userRepository).countByUsernameOrEmail(validRequest.username(), validRequest.email());
        verify(passwordEncoder, never()).encode(anyString());
        verify(userMapper, never()).createUserRequestToUser(any(), anyString(), any());
        verify(userRepository, never()).save(any(UserEntity.class));
    }

    @Test
    void create_ShouldUseProvidedValues() {
        when(userRepository.countByUsernameOrEmail(anyString(), anyString())).thenReturn(0);
        when(passwordEncoder.encode(anyString())).thenReturn(encodedPassword);
        when(userMapper.createUserRequestToUser(any(), anyString(), any())).thenReturn(userEntity);
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToCreateUserResponse(any(UserEntity.class))).thenReturn(registerUserResponse);

        userService.create(validRequest);

        ArgumentCaptor<String> usernameCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> emailCaptor = ArgumentCaptor.forClass(String.class);
        verify(userRepository).countByUsernameOrEmail(usernameCaptor.capture(), emailCaptor.capture());
        
        assertEquals(validRequest.username(), usernameCaptor.getValue());
        assertEquals(validRequest.email(), emailCaptor.getValue());
        
        ArgumentCaptor<String> passwordCaptor = ArgumentCaptor.forClass(String.class);
        verify(passwordEncoder).encode(passwordCaptor.capture());
        assertEquals(validRequest.password(), passwordCaptor.getValue());
        
        ArgumentCaptor<RegisterUserRequest> requestCaptor = ArgumentCaptor.forClass(RegisterUserRequest.class);
        ArgumentCaptor<String> encodedPwCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Role> roleCaptor = ArgumentCaptor.forClass(Role.class);
        
        verify(userMapper).createUserRequestToUser(requestCaptor.capture(), encodedPwCaptor.capture(), roleCaptor.capture());
        assertEquals(validRequest, requestCaptor.getValue());
        assertEquals(encodedPassword, encodedPwCaptor.getValue());
        assertEquals(Role.USER, roleCaptor.getValue());
    }

    @Test
    void create_ShouldSaveUserAndReturnResponse() {
        when(userRepository.countByUsernameOrEmail(anyString(), anyString())).thenReturn(0);
        when(passwordEncoder.encode(anyString())).thenReturn(encodedPassword);
        when(userMapper.createUserRequestToUser(any(), anyString(), any())).thenReturn(userEntity);
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToCreateUserResponse(any(UserEntity.class))).thenReturn(registerUserResponse);

        ArgumentCaptor<UserEntity> userEntityCaptor = ArgumentCaptor.forClass(UserEntity.class);

        RegisterUserResponse result = userService.create(validRequest);

        verify(userRepository).save(userEntityCaptor.capture());
        UserEntity savedUser = userEntityCaptor.getValue();
        assertNotNull(savedUser);
        assertEquals(userEntity, savedUser);
        
        verify(userMapper).userToCreateUserResponse(savedUser);
        assertEquals(registerUserResponse, result);
    }

    @Test
    void getUserProfileInfo_ExistingUser_ShouldReturnUserProfileResponse() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        UserProfileResponse result = userService.getUserProfileInfo(userId);

        assertNotNull(result);
        assertEquals(userProfileResponse.username(), result.username());
        assertEquals(userProfileResponse.email(), result.email());
        assertEquals(userProfileResponse.favouriteGenres(), result.favouriteGenres());
        assertEquals(userProfileResponse.favouriteArtists(), result.favouriteArtists());

        verify(userRepository).findById(userId);
        verify(userMapper).userToUserProfileResponse(userEntity);
    }

    @Test
    void getUserProfileInfo_NonExistingUser_ShouldThrowException() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.getUserProfileInfo(userId));

        assertEquals(ErrorCode.RECORD_NOT_FOUND, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(userMapper, never()).userToUserProfileResponse(any());
    }

    @Test
    void getUserProfileInfo_ShouldPassCorrectUserId() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        userService.getUserProfileInfo(userId);

        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(userRepository).findById(userIdCaptor.capture());

        assertEquals(userId, userIdCaptor.getValue());
    }

    @Test
    void addNewFavouriteArtist_Success_ShouldAddArtistToFavourites() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(artistRepository.findById(artistId)).thenReturn(Optional.of(artistEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        UserProfileResponse result = userService.addNewFavouriteArtist(userId, artistId);

        assertNotNull(result);
        assertEquals(userProfileResponse, result);

        verify(userRepository).findById(userId);
        verify(artistRepository).findById(artistId);

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(userCaptor.capture());

        UserEntity savedUser = userCaptor.getValue();
        assertTrue(savedUser.getFavouriteArtists().contains(artistEntity));

        verify(userMapper).userToUserProfileResponse(userEntity);
    }

    @Test
    void addNewFavouriteArtist_UserNotFound_ShouldThrowException() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.addNewFavouriteArtist(userId, artistId));

        assertEquals(ErrorCode.RECORD_NOT_FOUND, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(artistRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void addNewFavouriteArtist_ArtistNotFound_ShouldThrowException() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(artistRepository.findById(artistId)).thenReturn(Optional.empty());

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.addNewFavouriteArtist(userId, artistId));

        assertEquals(ErrorCode.RECORD_NOT_FOUND, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(artistRepository).findById(artistId);
        verify(userRepository, never()).save(any());
    }

    @Test
    void addNewFavouriteArtist_ArtistAlreadyInFavourites_ShouldThrowException() {
        userEntity.setFavouriteArtists(new ArrayList<>(List.of(artistEntity)));

        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(artistRepository.findById(artistId)).thenReturn(Optional.of(artistEntity));

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.addNewFavouriteArtist(userId, artistId));

        assertEquals(ErrorCode.EXISTING_FAVOURITE_ARTIST, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(artistRepository).findById(artistId);
        verify(userRepository, never()).save(any());
    }

    @Test
    void addNewFavouriteArtist_ShouldPassCorrectIds() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(artistRepository.findById(artistId)).thenReturn(Optional.of(artistEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        userService.addNewFavouriteArtist(userId, artistId);

        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(userRepository).findById(userIdCaptor.capture());
        assertEquals(userId, userIdCaptor.getValue());

        ArgumentCaptor<UUID> artistIdCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(artistRepository).findById(artistIdCaptor.capture());
        assertEquals(artistId, artistIdCaptor.getValue());
    }

    @Test
    void addNewFavouriteGenre_Success_ShouldAddGenreToFavourites() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(genreRepository.findByName(genreName)).thenReturn(Optional.of(genreEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        UserProfileResponse result = userService.addNewFavouriteGenre(userId, genreName);

        assertNotNull(result);
        assertEquals(userProfileResponse, result);

        verify(userRepository).findById(userId);
        verify(genreRepository).findByName(genreName);

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(userCaptor.capture());

        UserEntity savedUser = userCaptor.getValue();
        assertTrue(savedUser.getFavouriteGenres().contains(genreEntity));

        verify(userMapper).userToUserProfileResponse(userEntity);
    }

    @Test
    void addNewFavouriteGenre_UserNotFound_ShouldThrowException() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.addNewFavouriteGenre(userId, genreName));

        assertEquals(ErrorCode.RECORD_NOT_FOUND, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(genreRepository, never()).findByName(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void addNewFavouriteGenre_GenreNotFound_ShouldThrowException() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(genreRepository.findByName(genreName)).thenReturn(Optional.empty());

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.addNewFavouriteGenre(userId, genreName));

        assertEquals(ErrorCode.NON_EXISTING_GENRE, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(genreRepository).findByName(genreName);
        verify(userRepository, never()).save(any());
    }

    @Test
    void addNewFavouriteGenre_GenreAlreadyInFavourites_ShouldThrowException() {
        userEntity.setFavouriteGenres(new ArrayList<>(List.of(genreEntity)));

        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(genreRepository.findByName(genreName)).thenReturn(Optional.of(genreEntity));

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.addNewFavouriteGenre(userId, genreName));

        assertEquals(ErrorCode.EXISTING_FAVOURITE_GENRE, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(genreRepository).findByName(genreName);
        verify(userRepository, never()).save(any());
    }

    @Test
    void addNewFavouriteGenre_ShouldPassCorrectValues() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(genreRepository.findByName(genreName)).thenReturn(Optional.of(genreEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        userService.addNewFavouriteGenre(userId, genreName);

        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(userRepository).findById(userIdCaptor.capture());
        assertEquals(userId, userIdCaptor.getValue());

        ArgumentCaptor<String> genreNameCaptor = ArgumentCaptor.forClass(String.class);
        verify(genreRepository).findByName(genreNameCaptor.capture());
        assertEquals(genreName, genreNameCaptor.getValue());
    }

    @Test
    void removeArtistFromFavourites_Success_ShouldRemoveArtist() {
        userEntity.setFavouriteArtists(new ArrayList<>(List.of(artistEntity)));

        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(artistRepository.findById(artistId)).thenReturn(Optional.of(artistEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        UserProfileResponse result = userService.removeArtistFromFavourites(userId, artistId);

        assertNotNull(result);
        assertEquals(userProfileResponse, result);

        verify(userRepository).findById(userId);
        verify(artistRepository).findById(artistId);

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(userCaptor.capture());

        UserEntity savedUser = userCaptor.getValue();
        assertFalse(savedUser.getFavouriteArtists().contains(artistEntity));

        verify(userMapper).userToUserProfileResponse(userEntity);
    }

    @Test
    void removeArtistFromFavourites_UserNotFound_ShouldThrowException() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.removeArtistFromFavourites(userId, artistId));

        assertEquals(ErrorCode.RECORD_NOT_FOUND, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(artistRepository, never()).findById(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void removeArtistFromFavourites_ArtistNotFound_ShouldThrowException() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(artistRepository.findById(artistId)).thenReturn(Optional.empty());

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.removeArtistFromFavourites(userId, artistId));

        assertEquals(ErrorCode.RECORD_NOT_FOUND, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(artistRepository).findById(artistId);
        verify(userRepository, never()).save(any());
    }

    @Test
    void removeArtistFromFavourites_ArtistNotInFavourites_ShouldRemoveAndReturnResponse() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(artistRepository.findById(artistId)).thenReturn(Optional.of(artistEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        UserProfileResponse result = userService.removeArtistFromFavourites(userId, artistId);

        assertNotNull(result);
        assertEquals(userProfileResponse, result);

        verify(userRepository).save(any(UserEntity.class));
        verify(userMapper).userToUserProfileResponse(userEntity);
    }

    @Test
    void removeArtistFromFavourites_ShouldPassCorrectIds() {
        userEntity.setFavouriteArtists(new ArrayList<>(List.of(artistEntity)));

        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(artistRepository.findById(artistId)).thenReturn(Optional.of(artistEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        userService.removeArtistFromFavourites(userId, artistId);

        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(userRepository).findById(userIdCaptor.capture());
        assertEquals(userId, userIdCaptor.getValue());

        ArgumentCaptor<UUID> artistIdCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(artistRepository).findById(artistIdCaptor.capture());
        assertEquals(artistId, artistIdCaptor.getValue());
    }

    @Test
    void removeGenreFromFavourites_Success_ShouldRemoveGenre() {
        userEntity.setFavouriteGenres(new ArrayList<>(List.of(genreEntity)));

        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(genreRepository.findByName(genreName)).thenReturn(Optional.of(genreEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        UserProfileResponse result = userService.removeGenreFromFavourites(userId, genreName);

        assertNotNull(result);
        assertEquals(userProfileResponse, result);

        verify(userRepository).findById(userId);
        verify(genreRepository).findByName(genreName);

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(userCaptor.capture());

        UserEntity savedUser = userCaptor.getValue();
        assertFalse(savedUser.getFavouriteGenres().contains(genreEntity));

        verify(userMapper).userToUserProfileResponse(userEntity);
    }

    @Test
    void removeGenreFromFavourites_UserNotFound_ShouldThrowException() {
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.removeGenreFromFavourites(userId, genreName));

        assertEquals(ErrorCode.RECORD_NOT_FOUND, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(genreRepository, never()).findByName(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void removeGenreFromFavourites_GenreNotFound_ShouldThrowException() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(genreRepository.findByName(genreName)).thenReturn(Optional.empty());

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.removeGenreFromFavourites(userId, genreName));

        assertEquals(ErrorCode.NON_EXISTING_GENRE, exception.getMessageKey());

        verify(userRepository).findById(userId);
        verify(genreRepository).findByName(genreName);
        verify(userRepository, never()).save(any());
    }

    @Test
    void removeGenreFromFavourites_GenreNotInFavourites_ShouldRemoveAndReturnResponse() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(genreRepository.findByName(genreName)).thenReturn(Optional.of(genreEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        UserProfileResponse result = userService.removeGenreFromFavourites(userId, genreName);

        assertNotNull(result);
        assertEquals(userProfileResponse, result);

        verify(userRepository).save(any(UserEntity.class));
        verify(userMapper).userToUserProfileResponse(userEntity);
    }

    @Test
    void removeGenreFromFavourites_ShouldPassCorrectValues() {
        userEntity.setFavouriteGenres(new ArrayList<>(List.of(genreEntity)));

        when(userRepository.findById(userId)).thenReturn(Optional.of(userEntity));
        when(genreRepository.findByName(genreName)).thenReturn(Optional.of(genreEntity));
        when(userRepository.save(any(UserEntity.class))).thenReturn(userEntity);
        when(userMapper.userToUserProfileResponse(userEntity)).thenReturn(userProfileResponse);

        userService.removeGenreFromFavourites(userId, genreName);

        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(userRepository).findById(userIdCaptor.capture());
        assertEquals(userId, userIdCaptor.getValue());

        ArgumentCaptor<String> genreNameCaptor = ArgumentCaptor.forClass(String.class);
        verify(genreRepository).findByName(genreNameCaptor.capture());
        assertEquals(genreName, genreNameCaptor.getValue());
    }

    @Test
    void updateAvatar_Success_ShouldUpdateAndReturnTrue() throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);
        byte[] fileContent = "test content".getBytes();

        when(mockFile.getBytes()).thenReturn(fileContent);
        when(mockFile.getContentType()).thenReturn("image/jpeg");
        when(mockFile.getOriginalFilename()).thenReturn("avatar.jpg");
        when(mockFile.getSize()).thenReturn(1024L);

        boolean result = userService.updateAvatar(userId, mockFile);

        assertTrue(result);

        verify(imageRepository).deleteByUserId(userId);

        ArgumentCaptor<ImageEntity> imageCaptor = ArgumentCaptor.forClass(ImageEntity.class);
        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(imageRepository).saveImage(imageCaptor.capture(), userIdCaptor.capture());

        ImageEntity savedImage = imageCaptor.getValue();
        assertEquals(userId, savedImage.getUserId());
        assertEquals(fileContent, savedImage.getContent());
        assertEquals("image/jpeg", savedImage.getMimeType());
        assertEquals("avatar.jpg", savedImage.getFileName());
        assertEquals(1024L, savedImage.getFileSize());
        assertEquals(userId, userIdCaptor.getValue());
    }

    @Test
    void updateAvatar_NullFile_ShouldThrowException() {
        LocalException exception = assertThrows(LocalException.class,
                () -> userService.updateAvatar(userId, null));

        assertEquals(ErrorCode.BAD_REQUEST, exception.getMessageKey());

        verify(imageRepository, never()).deleteByUserId(any());
        verify(imageRepository, never()).saveImage(any(), any());
    }

    @Test
    void updateAvatar_EmptyFile_ShouldThrowException() {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(true);

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.updateAvatar(userId, mockFile));

        assertEquals(ErrorCode.BAD_REQUEST, exception.getMessageKey());

        verify(imageRepository, never()).deleteByUserId(any());
        verify(imageRepository, never()).saveImage(any(), any());
    }

    @Test
    void updateAvatar_InvalidFileType_ShouldThrowException() {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getContentType()).thenReturn("application/pdf");

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.updateAvatar(userId, mockFile));

        assertEquals(ErrorCode.BAD_REQUEST, exception.getMessageKey());

        verify(imageRepository, never()).deleteByUserId(any());
        verify(imageRepository, never()).saveImage(any(), any());
    }

    @Test
    void updateAvatar_IOExceptionOnFileProcessing_ShouldThrowException() throws IOException {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getContentType()).thenReturn("image/jpeg");
        when(mockFile.getBytes()).thenThrow(new IOException("Test IO exception"));

        LocalException exception = assertThrows(LocalException.class,
                () -> userService.updateAvatar(userId, mockFile));

        assertEquals(ErrorCode.BAD_REQUEST, exception.getMessageKey());

        verify(imageRepository).deleteByUserId(userId);
        verify(imageRepository, never()).saveImage(any(), any());
    }

    @Test
    void getAvatarByUserId_Success_ShouldReturnImageDto() {
        byte[] content = "test image content".getBytes();
        String mimeType = "image/jpeg";
        String fileName = "avatar.jpg";
        Long fileSize = 1024L;

        Object[] imageData = new Object[] { content, mimeType, fileName, fileSize };

        when(imageRepository.findImageByUserId(userId)).thenReturn(imageData);

        ImageDto result = userService.getAvatarByUserId(userId);

        assertNotNull(result);
        assertEquals(content, result.getContent());
        assertEquals(mimeType, result.getMimeType());
        assertEquals(fileName, result.getFileName());
        assertEquals(fileSize, result.getFileSize());

        verify(imageRepository).findImageByUserId(userId);
    }

    @Test
    void getAvatarByUserId_NoAvatar_ShouldReturnNull() {
        when(imageRepository.findImageByUserId(userId)).thenReturn(null);

        ImageDto result = userService.getAvatarByUserId(userId);

        assertNull(result);
        verify(imageRepository).findImageByUserId(userId);
    }

    @Test
    void getAvatarByUserId_ShouldPassCorrectUserId() {
        when(imageRepository.findImageByUserId(userId)).thenReturn(null);

        userService.getAvatarByUserId(userId);

        ArgumentCaptor<UUID> userIdCaptor = ArgumentCaptor.forClass(UUID.class);
        verify(imageRepository).findImageByUserId(userIdCaptor.capture());
        assertEquals(userId, userIdCaptor.getValue());
    }
}