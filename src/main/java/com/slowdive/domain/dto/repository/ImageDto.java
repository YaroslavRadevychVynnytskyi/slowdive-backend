package com.slowdive.domain.dto.repository;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ImageDto {
    private byte[] content;
    private String mimeType;
    private String fileName;
    private Long fileSize;
}
