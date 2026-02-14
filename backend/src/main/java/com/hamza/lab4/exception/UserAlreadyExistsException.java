package com.hamza.lab4.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
