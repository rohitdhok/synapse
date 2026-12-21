package com.synapse.backend.exception;

public class DeckNotFoundException extends RuntimeException {
    public  DeckNotFoundException(String message) {
        super(message);
    }
}
