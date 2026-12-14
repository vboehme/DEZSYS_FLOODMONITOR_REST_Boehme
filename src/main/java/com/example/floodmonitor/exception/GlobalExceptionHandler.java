package com.example.floodmonitor.exception;

import com.example.floodmonitor.model.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StationNotFoundException.class)
    public ResponseEntity<ApiError> handleNotFound(StationNotFoundException ex, HttpServletRequest request) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI(), MediaType.APPLICATION_JSON);
    }

    @ExceptionHandler({InvalidParameterException.class, MethodArgumentTypeMismatchException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiError> handleBadRequest(Exception ex, HttpServletRequest request) {
        String msg = ex instanceof MethodArgumentTypeMismatchException
                ? "Ungueltiger Parameterwert: " + ex.getMessage()
                : ex.getMessage();
        return buildError(HttpStatus.BAD_REQUEST, msg, request.getRequestURI(), MediaType.APPLICATION_JSON);
    }

    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ApiError> handleNotAcceptable(HttpMediaTypeNotAcceptableException ex, HttpServletRequest request) {
        return buildError(HttpStatus.NOT_ACCEPTABLE, "Angefordertes Format wird nicht unterstuetzt",
                request.getRequestURI(), MediaType.APPLICATION_JSON);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex, HttpServletRequest request) {
        return buildError(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Medientyp wird nicht unterstuetzt",
                request.getRequestURI(), MediaType.APPLICATION_JSON);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGeneric(Exception ex, HttpServletRequest request) {
        return buildError(HttpStatus.INTERNAL_SERVER_ERROR, "Interner Serverfehler aufgetreten",
                request.getRequestURI(), MediaType.APPLICATION_JSON);
    }

    private ResponseEntity<ApiError> buildError(HttpStatus status, String message, String path, MediaType mediaType) {
        ApiError body = new ApiError(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path
        );
        return ResponseEntity.status(status).contentType(mediaType).body(body);
    }
}