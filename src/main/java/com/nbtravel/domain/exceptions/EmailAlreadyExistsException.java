package com.nbtravel.domain.exceptions;

public class EmailAlreadyExistsException extends DomainException {
    public EmailAlreadyExistsException(String email) {
        super("Email đã được sử dụng: " + email);
    }
}