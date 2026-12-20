package com.pup.taguig.myblog.controller;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.pup.taguig.myblog.dto.ApiErrorResponseDTO;
import com.pup.taguig.myblog.service.impl.BlogServiceImpl;
import com.pup.taguig.myblog.service.impl.CommentServiceImpl;
import com.pup.taguig.myblog.service.impl.TrashServiceImpl;
import com.pup.taguig.myblog.service.impl.UserServiceImpl;
import com.pup.taguig.myblog.service.support.QuerySupport;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String VALIDATION_MESSAGE = "Validation failed. Please check the highlighted fields.";
    private static final String EMAIL_TAKEN_MESSAGE = "That email is already used.";

    @ExceptionHandler({
            UserServiceImpl.UserNotFoundException.class,
            BlogServiceImpl.BlogNotFoundException.class,
            CommentServiceImpl.BlogNotFoundException.class,
            CommentServiceImpl.CommentNotFoundException.class,
            TrashServiceImpl.TrashItemNotFoundException.class
    })
    public ResponseEntity<ApiErrorResponseDTO> handleNotFound(
            RuntimeException ex,
            HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), Map.of(), request);
    }

    @ExceptionHandler(UserServiceImpl.DuplicateEmailException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleDuplicateEmail(
            UserServiceImpl.DuplicateEmailException ex,
            HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), Map.of("email", ex.getMessage()), request);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleDuplicateKey(
            DuplicateKeyException ex,
            HttpServletRequest request) {
        String detail = ex.getMostSpecificCause() == null
                ? ""
                : String.valueOf(ex.getMostSpecificCause().getMessage());
        if (detail.contains("uq_users_email")) {
            return build(HttpStatus.CONFLICT, EMAIL_TAKEN_MESSAGE, Map.of("email", EMAIL_TAKEN_MESSAGE), request);
        }
        return build(HttpStatus.BAD_REQUEST, "The request could not be saved.", Map.of(), request);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleDataIntegrity(
            DataIntegrityViolationException ex,
            HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "The request could not be saved.", Map.of(), request);
    }

    @ExceptionHandler(QuerySupport.FieldValidationException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleFieldValidation(
            QuerySupport.FieldValidationException ex,
            HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, VALIDATION_MESSAGE, ex.getFieldErrors(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return build(HttpStatus.BAD_REQUEST, VALIDATION_MESSAGE, fieldErrors, request);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleBind(
            BindException ex,
            HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage());
        }
        return build(HttpStatus.BAD_REQUEST, VALIDATION_MESSAGE, fieldErrors, request);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleConstraintViolation(
            ConstraintViolationException ex,
            HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getConstraintViolations().forEach(violation -> {
            String path = violation.getPropertyPath().toString();
            String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
            fieldErrors.putIfAbsent(field, violation.getMessage());
        });
        return build(HttpStatus.BAD_REQUEST, VALIDATION_MESSAGE, fieldErrors, request);
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleHandlerMethodValidation(
            HandlerMethodValidationException ex,
            HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getAllErrors().forEach(error -> {
            String field = error instanceof FieldError fieldError ? fieldError.getField() : "request";
            fieldErrors.putIfAbsent(field, error.getDefaultMessage());
        });
        return build(HttpStatus.BAD_REQUEST, VALIDATION_MESSAGE, fieldErrors, request);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request) {
        String name = ex.getName();
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        fieldErrors.put(name, "Must be a whole number.");
        return build(HttpStatus.BAD_REQUEST, "Invalid value for parameter '" + name + "'.", fieldErrors, request);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleMissingParameter(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        fieldErrors.put(ex.getParameterName(), "This parameter is required.");
        return build(HttpStatus.BAD_REQUEST,
                "Missing required parameter '" + ex.getParameterName() + "'.", fieldErrors, request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleUnreadable(
            HttpMessageNotReadableException ex,
            HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Malformed request body.", Map.of(), request);
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleNoResource(
            NoResourceFoundException ex,
            HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, "Endpoint not found.", Map.of(), request);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Method not allowed.", Map.of(), request);
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiErrorResponseDTO> handleMediaTypeNotSupported(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request) {
        return build(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "Content type not supported. Use application/json.", Map.of(), request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiErrorResponseDTO> handleUnexpected(
            Exception ex,
            HttpServletRequest request) {
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred.", Map.of(), request);
    }

    private ResponseEntity<ApiErrorResponseDTO> build(
            HttpStatus status,
            String message,
            Map<String, String> fieldErrors,
            HttpServletRequest request) {
        ApiErrorResponseDTO body = new ApiErrorResponseDTO(
                LocalDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                fieldErrors,
                request.getRequestURI()
        );
        return ResponseEntity.status(status).body(body);
    }
}
