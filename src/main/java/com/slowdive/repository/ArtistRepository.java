package com.slowdive.repository;

import com.slowdive.domain.entity.ArtistEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ArtistRepository extends JpaRepository<ArtistEntity, UUID> {

}
