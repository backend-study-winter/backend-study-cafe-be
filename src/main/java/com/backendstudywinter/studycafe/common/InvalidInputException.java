package com.backendstudywinter.studycafe.common;

import lombok.Getter;

import java.util.List;

@Getter
public class InvalidInputException extends RuntimeException {

    private final List<ErrorResponse.FieldReason>errors;

    public InvalidInputException(List<ErrorResponse.FieldReason> errors) {

        super("입력값을 확인해주세요.");
        this.errors = errors;
    }
}
