package com.devsu.hackerearth.backend.account.exception;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<MessageError> handleNotFound(ResourceNotFoundException ex, HttpServletRequest req){
        MessageError error = new MessageError(
            HttpStatus.NOT_FOUND.value(),
            "NOT FOUND",
            ex.getMessage(),
            req.getRequestURI(),
            OffsetDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<MessageError> handleBadRequest(BadRequestException ex, HttpServletRequest req){
        MessageError error = new MessageError(
            HttpStatus.BAD_REQUEST.value(),
            "BAD REQUEST",
            ex.getMessage(),
            req.getRequestURI(),
            OffsetDateTime.now()
        );

        return ResponseEntity.badRequest().body(error);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<MessageError> handleGeneric(Exception ex, HttpServletRequest req){
        MessageError error = new MessageError(
            HttpStatus.INTERNAL_SERVER_ERROR.value(),
            "INTERNAL SERVER ERROR",
            ex.getMessage(),
            req.getRequestURI(),
            OffsetDateTime.now()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
    
    @ExceptionHandler(InsufficientBalanceExeption.class)
    public ResponseEntity<MessageError> handleInsufficientBalance(InsufficientBalanceExeption ex, HttpServletRequest req){
        MessageError error = new MessageError(
            HttpStatus.CONFLICT.value(),
            "INSUFFICIENT_BALANCE",
            ex.getMessage(),
            req.getRequestURI(),
            OffsetDateTime.now()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
}
