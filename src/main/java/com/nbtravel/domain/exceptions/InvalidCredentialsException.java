package com.nbtravel.domain.exceptions;

/**
 * Sai mật khẩu khi đăng nhập.
 * Trả về số lần còn lại để người dùng biết.
 *
 * Lưu ý bảo mật: Message không được tiết lộ
 * "email đúng nhưng sai password" — luôn dùng message chung chung.
 */
public class InvalidCredentialsException extends DomainException {

    private final int remainingAttempts;

    public InvalidCredentialsException(int remainingAttempts) {
        super(remainingAttempts > 0
                ? "Email hoặc mật khẩu không đúng. Còn %d lần thử.".formatted(remainingAttempts)
                : "Email hoặc mật khẩu không đúng."
        );
        this.remainingAttempts = remainingAttempts;
    }

    public int getRemainingAttempts() {
        return remainingAttempts;
    }
}