package com.challenge.bank.dto;

import com.challenge.bank.domain.Status;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record StudentDto(
        @NotNull(message = "Student ID is required")
        @Min(value = 1, message = "ID must be a positive number (minimum {value})")
        Long id,

        @NotBlank(message = "Name cannot be empty")
        String name,

        @NotBlank(message = "Surname cannot be empty")
        String surname,

        @NotNull(message = "Status is required. Use ACTIVE or INACTIVE")
        Status status,

        @NotNull(message = "Age is a mandatory field")
        @Min(value = 3, message = "The minimum age allowed is {value} years")
        @Max(value = 70, message = "The maximum age allowed is {value} years")
        Integer age
) {
}
