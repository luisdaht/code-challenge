package com.challenge.bank.domain;

import com.challenge.bank.exception.InvalidStatusException;
import com.fasterxml.jackson.annotation.JsonCreator;

public enum Status {
    ACTIVE,
    INACTIVE;

    @JsonCreator
    public static Status fromValue(String value) {
        for (Status status : Status.values()) {
            if (status.name().equalsIgnoreCase(value)) {
                return status;
            }
        }
        throw new InvalidStatusException("Invalid status. Must be ACTIVE or INACTIVE"
        );
    }
}
