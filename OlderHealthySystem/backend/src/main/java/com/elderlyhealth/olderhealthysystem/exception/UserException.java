package com.elderlyhealth.olderhealthysystem.exception;

import org.springframework.http.HttpStatus;

public class UserException extends RuntimeException {
    private HttpStatus status = HttpStatus.BAD_REQUEST;
    private String errorCode = "USER_ERROR";

    public UserException(String message) {
        super(message);
    }

    public UserException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public UserException(String message, HttpStatus status, String errorCode) {
        super(message);
        this.status = status;
        this.errorCode = errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

    public void setStatus(HttpStatus status) {
        this.status = status;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}