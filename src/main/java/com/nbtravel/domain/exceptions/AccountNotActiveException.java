package com.nbtravel.domain.exceptions;

/**
 * Tài khoản chưa được duyệt (PENDING) hoặc đã bị khóa (LOCKED)
 * → Không thể đăng nhập
 */
public class AccountNotActiveException extends DomainException {

    public AccountNotActiveException(String status) {
        super(buildMessage(status));
    }

    private static String buildMessage(String status) {
        return switch (status) {
            case "PENDING" -> "Tài khoản đang chờ Admin xét duyệt, vui lòng thử lại sau.";
            case "LOCKED"  -> "Tài khoản đã bị khóa. Vui lòng liên hệ Admin để được hỗ trợ.";
            default        -> "Tài khoản không hợp lệ, trạng thái: " + status;
        };
    }
}