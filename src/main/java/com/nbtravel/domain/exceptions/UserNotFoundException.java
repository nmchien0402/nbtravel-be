package com.nbtravel.domain.exceptions;

public class UserNotFoundException extends DomainException {
    public UserNotFoundException(String email) {
        super("Không tìm thấy tài khoản với email: " + email);
    }
}