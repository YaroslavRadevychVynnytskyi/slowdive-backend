package com.slowdive.domain.exception;

import lombok.Getter;

@Getter
public class LocalException extends RuntimeException {

    private final String messageKey;
    private final Exception exception;

    public LocalException(String messageKey, Exception exception) {
        super(messageKey);
        this.messageKey = messageKey;
        this.exception = exception;
    }

    public LocalException(String messageKey) {
        this(messageKey, null);
    }
}
