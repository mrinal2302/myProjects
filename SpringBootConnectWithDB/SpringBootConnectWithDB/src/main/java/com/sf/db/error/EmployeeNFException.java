package com.sf.db.error;

public class EmployeeNFException extends RuntimeException{
    public EmployeeNFException() {
    }

    public EmployeeNFException(String message) {
        super(message);
    }

    public EmployeeNFException(String message, Throwable cause) {
        super(message, cause);
    }

    public EmployeeNFException(Throwable cause) {
        super(cause);
    }

    public EmployeeNFException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
