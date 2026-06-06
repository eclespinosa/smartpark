package com.eclespinosa.parkinglotmanagement.exception;

public class VehicleAlreadyExistsException extends RuntimeException {
    public VehicleAlreadyExistsException(String usernameAlreadyExists) {
        super(usernameAlreadyExists);
    }
}
