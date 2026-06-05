package com.eclespinosa.parkinglotmanagement.exception;

public class UsernameAlreadyExistsException extends RuntimeException {
    public UsernameAlreadyExistsException(String usernameAlreadyExists) {
        super(usernameAlreadyExists);
    }
}
