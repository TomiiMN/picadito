package com.tomasmendez.picadito.shared.exception;

public class ForbiddenOperationException extends RuntimeException {

    private final ErrorCode errorCode;

    public ForbiddenOperationException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
