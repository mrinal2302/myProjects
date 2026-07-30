package com.sf.db.entity;

import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
public class ErrorMessages {

    private HttpStatus status;
    private String message;
    public ErrorMessages(HttpStatus status, String message) {
        super();
        this.status = status;
        this.message = message;
    }
    public ErrorMessages() {
        super();
    }
    public HttpStatus getStatus() {
        return status;
    }
    public void setStatus(HttpStatus status) {
        this.status = status;
    }
    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    @Override
    public String toString() {
        return "ErrorMessage [status=" + status + ", message=" + message + "]";
    }



}