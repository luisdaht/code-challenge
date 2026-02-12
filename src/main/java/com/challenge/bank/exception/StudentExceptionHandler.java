package com.challenge.bank.exception;

import com.challenge.bank.dto.ResponseDto;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestControllerAdvice
public class StudentExceptionHandler {
    private static final String VALIDATION_FAILED_MESSAGE = "Validation failed";

    private static final String INVALID_REQUEST_MESSAGE = "Invalid request";

    @ExceptionHandler(DuplicateStudentException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public Mono<ResponseDto> handleDuplicateException(DuplicateStudentException e) {
        return Mono.just(new ResponseDto(e.getMessage()));
    }

    @ExceptionHandler(WebExchangeBindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Mono<ResponseDto> handleWebExchangeBindException(WebExchangeBindException e) {
        return Flux.fromIterable(e.getBindingResult().getFieldErrors())
                .collectMap(FieldError::getField, DefaultMessageSourceResolvable::getDefaultMessage)
                .map(errorsMap -> new ResponseDto(VALIDATION_FAILED_MESSAGE, errorsMap));
    }

    @ExceptionHandler(ServerWebInputException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Mono<ResponseDto> handleInvalidStatusException(ServerWebInputException e) {
        Throwable cause = e.getRootCause();
        if (cause instanceof InvalidStatusException ise) {
            return Mono.just(new ResponseDto(ise.getMessage()));
        }
        return Mono.just(new ResponseDto(INVALID_REQUEST_MESSAGE));
    }
}
