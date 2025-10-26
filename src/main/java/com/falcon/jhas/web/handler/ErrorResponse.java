package com.falcon.jhas.web.handler;

public record ErrorResponse(
        Integer status,
        String message,
        String body
){}

