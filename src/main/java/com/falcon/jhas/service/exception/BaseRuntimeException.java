package com.falcon.jhas.service.exception;

public abstract class BaseRuntimeException extends RuntimeException {

    private final String additionalInfo;

   public BaseRuntimeException(String message, String additionalInfo) {
        super(message);
        this.additionalInfo = additionalInfo;
    }

    public String getAdditionalInfo() {
        return additionalInfo;
    }
}
