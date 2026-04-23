package com.smartcampus.exceptions;

/*
 * Custom runtime exception thrown when trying to delete a room that has sensors.
 */
public class RoomNotEmptyException extends RuntimeException {

    /*
     * Creates a new exception with a custom message.
     */
    public RoomNotEmptyException(String message) {
        super(message);
    }
}
