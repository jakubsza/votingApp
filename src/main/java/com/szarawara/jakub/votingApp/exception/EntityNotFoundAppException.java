package com.szarawara.jakub.votingApp.exception;

public class EntityNotFoundAppException extends RuntimeException {
    public EntityNotFoundAppException(String message) {
        super(message);
    }
}