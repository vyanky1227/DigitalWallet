package com.wallet.exceptions;

/**
 * Exception thrown when attempting to register a user with an already existing userId or email.
 */
public class DuplicateUserException extends Exception {
    public DuplicateUserException(String message) {
        super(message);
    }
}
