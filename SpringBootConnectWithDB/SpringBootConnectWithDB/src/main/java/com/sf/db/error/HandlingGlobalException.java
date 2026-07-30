package com.sf.db.error;

import com.sf.db.entity.ErrorMessages;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

@ControllerAdvice
public class HandlingGlobalException {
    @ExceptionHandler(EmployeeNFException.class)
    public ResponseEntity<ErrorMessages> departmentNotfoundException(EmployeeNFException exception,
                                                                     WebRequest request) {

        ErrorMessages message = new ErrorMessages(HttpStatus.NOT_FOUND, exception.getMessage());

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(message);

    }
}

