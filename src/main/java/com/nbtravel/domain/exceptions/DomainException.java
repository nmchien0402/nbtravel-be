package com.nbtravel.domain.exceptions;

// ─── Base Domain Exception ────────────────────────────────────────────────────
// Tất cả domain exception kế thừa từ đây
// Dùng RuntimeException để không bắt buộc try-catch ở mọi nơi

public class DomainException extends RuntimeException {
    public DomainException(String message) {
        super(message);
    }
}