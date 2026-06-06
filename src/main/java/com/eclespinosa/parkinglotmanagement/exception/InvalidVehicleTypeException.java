package com.eclespinosa.parkinglotmanagement.exception;

public class InvalidVehicleTypeException extends RuntimeException {
    public InvalidVehicleTypeException(String usernameAlreadyExists) {
        super(usernameAlreadyExists);
    }
}
