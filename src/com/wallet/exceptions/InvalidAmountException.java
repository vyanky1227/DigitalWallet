package com.wallet.exceptions;

/**
 * Exception thrown when a given amount is invalid (e.g., negative or zero).
 */
public class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}
