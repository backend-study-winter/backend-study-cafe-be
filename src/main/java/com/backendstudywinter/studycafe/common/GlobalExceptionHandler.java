package com.backendstudywinter.studycafe.common;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<ErrorResponse> handleInvalidInput(InvalidInputException e){
        ErrorResponse body = new ErrorResponse("INVALID_INPUT",e.getMessage(),e.getErrors());
        return ResponseEntity.badRequest().body(body);
    }

}
