package com.backendstudywinter.studycafe.common;

import com.backendstudywinter.studycafe.post.PostNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.List;
import org.springframework.http.HttpStatus;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<ErrorResponse> handleInvalidInput(InvalidInputException e){
        ErrorResponse body = new ErrorResponse("INVALID_INPUT",e.getMessage(),e.getErrors());
        return ResponseEntity.badRequest().body(body);
    }
    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePostNotFound(PostNotFoundException e){
        ErrorResponse body = new ErrorResponse("POST_NOT_FOUND",e.getMessage(),List.of());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(body);
    }

}
