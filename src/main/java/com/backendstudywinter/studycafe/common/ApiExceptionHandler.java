
package com.backendstudywinter.studycafe.common;

import com.backendstudywinter.studycafe.post.PostService.InvalidInputException;
import com.backendstudywinter.studycafe.post.PostService.PostNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<ErrorResponse> handleInvalidInput(
            InvalidInputException exception
    ) {
        ErrorResponse response = new ErrorResponse(
                "INVALID_INPUT", "입력값을 확인해주세요.",
                List.of(new FieldError(exception.getField(),
                        exception.getReason()
                ))
        );

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(PostNotFoundException.class)
    public ResponseEntity<ErrorResponse> handlePostNotFound() {
        ErrorResponse response = new ErrorResponse(
                "POST_NOT_FOUND", "과제를 찾을 수 없습니다.",
                List.of()
        );

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    public record ErrorResponse(String code, String message, List<FieldError> errors) {}

    public record FieldError(String field, String reason) {}
}
