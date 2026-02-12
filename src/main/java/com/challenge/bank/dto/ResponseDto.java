package com.challenge.bank.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ResponseDto(String message, Map<String, String> errors) {
    public ResponseDto(String message) {
        this(message, null);
    }
}
