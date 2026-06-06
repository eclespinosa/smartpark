package com.eclespinosa.parkinglotmanagement.exception;

public class LotIdAlreadyExistsException extends RuntimeException {
    public LotIdAlreadyExistsException(String usernameAlreadyExists) {
        super(usernameAlreadyExists);
    }
}
