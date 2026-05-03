package com.nbtravel.domain.exceptions;

public class InvalidUserStateException extends DomainException {
    public InvalidUserStateException(String message) { super(message); }
}