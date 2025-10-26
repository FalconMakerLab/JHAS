package com.falcon.jhas.web.handler;

import com.falcon.jhas.service.exception.BaseRuntimeException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import reactor.core.publisher.Mono;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BaseRuntimeException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleBaseRuntimeError(
            BaseRuntimeException ex
    ) {

        return Mono.just(
                ResponseEntity.badRequest()
                        .body(
                                new ErrorResponse(
                                        400,
                                        ex.getMessage(),
                                        ex.getAdditionalInfo()
                                )
                        )
        );
    }

}