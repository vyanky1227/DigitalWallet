package com.wallet.exceptions;

/**
 * Exception thrown when trying to access or transfer to an account that does not exist.
 */
public class AccountNotFoundException extends Exception {
    public AccountNotFoundException(String message) {
        super(message);
    }
}
