package com.wallet.exceptions;

/**
 * Exception thrown upon failed authentication (invalid credentials).
 */
public class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}
