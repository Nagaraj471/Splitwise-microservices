package com.splitwise.balance_service.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(SettleMoneyException.class)
    public ResponseEntity<String> handleSettleMoneyException(SettleMoneyException exception){
        return ResponseEntity.ok("Money cannot be settled");
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleResourceNotFoundException(ResourceNotFoundException exception){
        return ResponseEntity.ok("Resource not found");
    }
}
