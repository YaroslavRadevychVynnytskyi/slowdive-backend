package com.slowdive.service;

import com.slowdive.domain.exception.ErrorCode;
import com.slowdive.domain.exception.LocalException;
import org.springframework.web.multipart.MultipartFile;

public abstract class BaseUserService {

    void validateFileInput(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new LocalException(ErrorCode.BAD_REQUEST);
        }
    }

    void validateImageFileType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new LocalException(ErrorCode.BAD_REQUEST);
        }
    }
}
