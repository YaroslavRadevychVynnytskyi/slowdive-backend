package com.slowdive.repository;

import com.slowdive.domain.entity.ImageEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public interface ImageRepository extends JpaRepository<ImageEntity, UUID> {

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO images (user_id, content, mime_type, file_name, file_size, created_at, updated_at) " +
            "VALUES (:userId, :#{#image.content}, :#{#image.mimeType}, :#{#image.fileName}, " +
            ":#{#image.fileSize}, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)", nativeQuery = true)
    void saveImage(ImageEntity image, UUID userId);

    @Query(value = "SELECT content, mime_type, file_name, file_size FROM images WHERE user_id = :userId",
            nativeQuery = true)
    Object findImageByUserId(UUID userId);

    @Modifying
    @Query(value = "DELETE FROM images WHERE user_id = :userId", nativeQuery = true)
    void deleteByUserId(UUID userId);
}
