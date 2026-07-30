package com.sf.db.exception.handler;

import com.sf.db.dto.ErrorResponse;
import com.sf.db.exception.*;
import com.sf.db.exception.mapper.ExceptionMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Global Exception Handler using @ControllerAdvice
 * Centralizes exception handling for the entire application
 * Uses ExceptionMapper to map exceptions to standardized error responses
 */
@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @Autowired
    private ExceptionMapper exceptionMapper;

    /**
     * Handle EmployeeNotFoundException
     * Occurs when trying to fetch/update/delete an employee that doesn't exist
     */
    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeNotFoundException(
            EmployeeNotFoundException ex,
            WebRequest request) {
        String path = getRequestPath(request);
        ErrorResponse errorResponse = exceptionMapper.mapEmployeeNotFoundException(ex, path);
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * Handle EmployeeValidationException
     * Occurs when employee data fails validation
     */
    @ExceptionHandler(EmployeeValidationException.class)
    public ResponseEntity<ErrorResponse> handleEmployeeValidationException(
            EmployeeValidationException ex,
            WebRequest request) {
        String path = getRequestPath(request);
        ErrorResponse errorResponse = exceptionMapper.mapEmployeeValidationException(ex, path);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle ResourceAlreadyExistsException
     * Occurs when trying to create an employee with duplicate email or unique constraint violation
     */
    @ExceptionHandler(ResourceAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleResourceAlreadyExistsException(
            ResourceAlreadyExistsException ex,
            WebRequest request) {
        String path = getRequestPath(request);
        ErrorResponse errorResponse = exceptionMapper.mapResourceAlreadyExistsException(ex, path);
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }

    /**
     * Handle BadRequestException
     * Occurs when request contains invalid data or malformed input
     */
    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequestException(
            BadRequestException ex,
            WebRequest request) {
        String path = getRequestPath(request);
        ErrorResponse errorResponse = exceptionMapper.mapBadRequestException(ex, path);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Handle IllegalArgumentException
     * Generic handler for illegal arguments
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex,
            WebRequest request) {
        String path = getRequestPath(request);
        ErrorResponse errorResponse = exceptionMapper.mapIllegalArgumentException(ex, path);
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    /**
     * Catch-all handler for any other exceptions
     * Logs the full stack trace for debugging
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex,
            WebRequest request) {
        String path = getRequestPath(request);
        ErrorResponse errorResponse = exceptionMapper.mapGenericException(ex, path);
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    /**
     * Extract request path from WebRequest
     */
    private String getRequestPath(WebRequest request) {
        return request.getDescription(false).replace("uri=", "");
    }
}
