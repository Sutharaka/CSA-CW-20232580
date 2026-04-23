package com.smartcampus.exceptions;

/*
 * Custom runtime exception thrown when sensor is under maintainense.
 */
public class SensorUnavailableException extends RuntimeException {

    /*
     * Creates a new exception with a custom message.
     */
    public SensorUnavailableException(String message) {
        super(message);
    }
}
