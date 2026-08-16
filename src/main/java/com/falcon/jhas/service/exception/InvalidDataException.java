package com.falcon.jhas.service.exception;

public class InvalidDataException extends BaseRuntimeException {
    public InvalidDataException(String message, String additionalInfo) {
        super(message, additionalInfo);
    }
}
