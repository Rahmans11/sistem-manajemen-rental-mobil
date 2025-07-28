package com.enigma.camp.teammate_scoring.exception;

import lombok.Data;

@Data
public class BusinessException extends RuntimeException{
    private final String errorCode;

    public BusinessException(String message) {
        super(message);
        this.errorCode = "BUSINESS ERROR";
    }

    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}
