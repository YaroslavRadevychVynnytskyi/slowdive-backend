package com.slowdive.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "images")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ImageEntity extends BaseEntity {

    @Lob
    @Column(nullable = false, columnDefinition = "BYTEA")
    private byte[] content;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private String mimeType;

    @Column(nullable = false)
    private String fileName;

    @Column(nullable = false)
    private Long fileSize;

}
