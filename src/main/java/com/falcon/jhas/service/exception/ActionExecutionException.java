package com.falcon.jhas.service.exception;

public class ActionExecutionException extends BaseRuntimeException {
    public ActionExecutionException(String message) {
        super(message, null);
    }

    public ActionExecutionException(String message, String actionResponse) {
        super(message, actionResponse);
    }
}
