package com.cafe.cafe.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {
    
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e){
        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        String message = e.getName() + "값이 올바르지 않습니다: " + e.getValue();
        return ResponseEntity.status(errorCode.getHttpStatus())
                            .body(ErrorResponse.of(errorCode, message));
    }
}
