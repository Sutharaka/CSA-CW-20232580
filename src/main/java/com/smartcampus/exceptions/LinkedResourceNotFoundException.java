package com.smartcampus.exceptions;

/*
 * Custom runtime exception thrown when a linked or related resource cannot be found.
 */
public class LinkedResourceNotFoundException extends RuntimeException {

    /*
     * Creates a new exception with a custom message.
     */
    public LinkedResourceNotFoundException(String message) {
        super(message);
    }
}
