package com.backendstudywinter.studycafe.common;

import com.backendstudywinter.studycafe.post.PostNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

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

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e){
        ErrorResponse body = new ErrorResponse("INVALID_INPUT","입력값을 확인해주세요.",
                List.of(new ErrorResponse.FieldReason(e.getName(),"숫자로 입력해주세요.")));
        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException e) {
        ErrorResponse body = new ErrorResponse("INVALID_INPUT", "입력값을 확인해주세요.",
                List.of(new ErrorResponse.FieldReason("body", "요청 본문의 형식을 확인해주세요.")));
        return ResponseEntity.badRequest().body(body);
    }
}

