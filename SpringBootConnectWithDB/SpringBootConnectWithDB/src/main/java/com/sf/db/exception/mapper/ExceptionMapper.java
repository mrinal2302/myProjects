package com.sf.db.exception.mapper;

import com.sf.db.dto.ErrorResponse;
import com.sf.db.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * ExceptionMapper - Maps custom exceptions to ErrorResponse DTOs
 * Centralizes exception-to-response mapping logic
 */
@Component
@Slf4j
public class ExceptionMapper {

    /**
     * Map EmployeeNotFoundException to ErrorResponse
     */
    public ErrorResponse mapEmployeeNotFoundException(EmployeeNotFoundException ex, String path) {
        log.error("Employee not found: {}", ex.getMessage());
        return ErrorResponse.builder()
                .status(HttpStatus.NOT_FOUND.value())
                .message(ex.getMessage())
                .error("Employee Not Found")
                .path(path)
                .exception(EmployeeNotFoundException.class.getSimpleName())
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }

    /**
     * Map EmployeeValidationException to ErrorResponse
     */
    public ErrorResponse mapEmployeeValidationException(EmployeeValidationException ex, String path) {
        log.error("Validation error: {}", ex.getMessage());
        return ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .error("Validation Error")
                .path(path)
                .exception(EmployeeValidationException.class.getSimpleName())
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }

    /**
     * Map ResourceAlreadyExistsException to ErrorResponse
     */
    public ErrorResponse mapResourceAlreadyExistsException(ResourceAlreadyExistsException ex, String path) {
        log.error("Resource already exists: {}", ex.getMessage());
        return ErrorResponse.builder()
                .status(HttpStatus.CONFLICT.value())
                .message(ex.getMessage())
                .error("Resource Already Exists")
                .path(path)
                .exception(ResourceAlreadyExistsException.class.getSimpleName())
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }

    /**
     * Map BadRequestException to ErrorResponse
     */
    public ErrorResponse mapBadRequestException(BadRequestException ex, String path) {
        log.error("Bad request: {}", ex.getMessage());
        return ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .error("Bad Request")
                .path(path)
                .exception(BadRequestException.class.getSimpleName())
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }

    /**
     * Map generic Exception to ErrorResponse
     */
    public ErrorResponse mapGenericException(Exception ex, String path) {
        log.error("Internal server error: ", ex);
        return ErrorResponse.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message("An unexpected error occurred")
                .error("Internal Server Error")
                .path(path)
                .exception(ex.getClass().getSimpleName())
                .details(ex.getMessage())
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }

    /**
     * Map IllegalArgumentException to ErrorResponse
     */
    public ErrorResponse mapIllegalArgumentException(IllegalArgumentException ex, String path) {
        log.error("Invalid argument: {}", ex.getMessage());
        return ErrorResponse.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .error("Invalid Argument")
                .path(path)
                .exception(IllegalArgumentException.class.getSimpleName())
                .timestamp(java.time.LocalDateTime.now())
                .build();
    }
}
