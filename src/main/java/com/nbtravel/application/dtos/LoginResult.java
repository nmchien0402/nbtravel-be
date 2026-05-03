package com.nbtravel.application.dtos;

/**
 * Result DTO: Kết quả trả về sau đăng nhập thành công
 * Dùng record: bất biến, chỉ mang data
 *
 * Trả về: accessToken + thông tin user cơ bản (fullName, email, role)
 * KHÔNG trả về: password, failedLoginCount, phoneNumber
 */
public record LoginResult(
        String accessToken,
        String tokenType,       // Luôn là "Bearer"
        long   expiresIn,       // Thời gian hết hạn (ms)
        String fullName,
        String email,
        String role
) {
    /** Factory method: tạo result với tokenType mặc định là "Bearer" */
    public static LoginResult of(String accessToken,
                                 long expiresIn,
                                 String fullName,
                                 String email,
                                 String role) {
        return new LoginResult(accessToken, "Bearer", expiresIn, fullName, email, role);
    }
}