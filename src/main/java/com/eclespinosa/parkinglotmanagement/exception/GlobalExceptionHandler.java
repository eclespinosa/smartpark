package com.eclespinosa.parkinglotmanagement.exception;

import com.eclespinosa.parkinglotmanagement.dto.ErrorResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private ErrorResponseDto populateErrorResponseDto(String message, HttpStatus status, String path) {
        return ErrorResponseDto.builder()
                .timestamp(Instant.now())
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(path)
                .build();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleException(Exception e, HttpServletRequest request) {
        e.printStackTrace();
        var response = populateErrorResponseDto(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR, request.getRequestURI());
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponseDto> handleRuntimeException(Exception e, HttpServletRequest request) {
        e.printStackTrace();
        var response = populateErrorResponseDto(e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                request.getRequestURI());
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(response);
    }

    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleUserRegistrationException(UsernameAlreadyExistsException e, HttpServletRequest request) {
        var response = populateErrorResponseDto(e.getMessage(),
                HttpStatus.CONFLICT,
                request.getRequestURI());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponseDto> handleBadCredentials(BadCredentialsException e, HttpServletRequest request) {
        var response = populateErrorResponseDto(e.getMessage(),
                HttpStatus.BAD_REQUEST,
                request.getRequestURI());
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(LotIdAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleLotIdAlreadyExistsException(LotIdAlreadyExistsException e, HttpServletRequest request) {
        var response = populateErrorResponseDto(e.getMessage(),
                HttpStatus.CONFLICT,
                request.getRequestURI());
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(response);
    }
}
