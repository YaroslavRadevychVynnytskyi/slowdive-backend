package com.slowdive.controller.advice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.slowdive.domain.exception.ApiExceptionResponse;
import com.slowdive.domain.exception.ErrorCode;
import com.slowdive.domain.exception.LocalException;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.io.IOException;
import java.util.Locale;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;
    private final ObjectMapper objectMapper;

    @ExceptionHandler(LocalException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiExceptionResponse handleException(LocalException ex) {
        log.warn("Api exception occurred: {}", ex.getMessage());
        String messageKey = ex.getMessageKey();
        String message = messageSource.getMessage(messageKey, null, Locale.ENGLISH);

        return new ApiExceptionResponse(messageKey, message);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiExceptionResponse handleException(MethodArgumentNotValidException ex) {
        log.warn("Validation exception occurred: {}", ex.getMessage());

        return new ApiExceptionResponse(ErrorCode.VALIDATION_ERROR, ex.getBindingResult().getAllErrors().getFirst().getDefaultMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ApiExceptionResponse handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex) {
        log.warn("File upload size exceeded: {}", ex.getMessage());
        return new ApiExceptionResponse(ErrorCode.FILE_TOO_LARGE, "File is too large");
    }

    public void handleExceptionManually(HttpServletResponse response, Exception e) throws IOException {
        log.warn("Api exception occurred: {}", e.getMessage());

        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        String messageKey = ErrorCode.AUTHENTICATION_ERROR;
        String message = e.getMessage();
        if (e instanceof LocalException) {
            messageKey = ((LocalException) e).getMessageKey();
            message = messageSource.getMessage(messageKey, null, Locale.ENGLISH);
        }

        ApiExceptionResponse errorResponse = new ApiExceptionResponse(messageKey, message);
        response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
    }
}
