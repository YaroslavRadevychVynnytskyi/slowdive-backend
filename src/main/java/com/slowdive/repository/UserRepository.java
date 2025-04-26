package com.slowdive.repository;

import com.slowdive.domain.entity.UserEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    @EntityGraph(attributePaths = {"favouriteGenres", "favouriteGenres"})
    Optional<UserEntity> findById(UUID userId);

    Optional<UserEntity> findByUsername(String username);

    int countByUsernameOrEmail(String username, String email);
}
