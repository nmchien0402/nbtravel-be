package com.nbtravel.presentation.advice;

import com.nbtravel.domain.exceptions.*;
import com.nbtravel.presentation.dtos.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * Global Exception Handler
 *
 * Map exception → HTTP status code:
 *
 * EmailAlreadyExistsException   → 409 Conflict
 * AccountNotActiveException     → 403 Forbidden
 * UserNotFoundException         → 401 Unauthorized  ← dùng 401 (không tiết lộ user tồn tại)
 * InvalidCredentialsException   → 401 Unauthorized
 * InvalidUserStateException     → 422 Unprocessable Entity
 * DomainException (base)        → 400 Bad Request
 * MethodArgumentNotValidException → 400 Bad Request
 * Exception (catch-all)         → 500 Internal Server Error
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Email đã tồn tại → 409 */
    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<?>> handleEmailAlreadyExists(
            EmailAlreadyExistsException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(ApiResponse.fail(ex.getMessage()));
    }

    /**
     * Tài khoản PENDING hoặc LOCKED → 403
     * Dùng 403 (Forbidden) thay vì 401 vì user đã xác thực được email
     * nhưng bị từ chối vì trạng thái tài khoản
     */
    @ExceptionHandler(AccountNotActiveException.class)
    public ResponseEntity<ApiResponse<?>> handleAccountNotActive(
            AccountNotActiveException ex) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(ApiResponse.fail(ex.getMessage()));
    }

    /**
     * User không tồn tại → 401 (không dùng 404 để tránh lộ thông tin)
     * Attacker không biết được email đó có tồn tại trong hệ thống không
     */
    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleUserNotFound(
            UserNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.fail("Email hoặc mật khẩu không đúng"));
    }

    /**
     * Sai mật khẩu → 401
     * Trả về message kèm số lần thử còn lại
     */
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidCredentials(
            InvalidCredentialsException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(ApiResponse.fail(ex.getMessage()));
    }

    /** Sai trạng thái domain → 422 */
    @ExceptionHandler(InvalidUserStateException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidUserState(
            InvalidUserStateException ex) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(ApiResponse.fail(ex.getMessage()));
    }

    /** Mọi DomainException còn lại → 400 */
    @ExceptionHandler(DomainException.class)
    public ResponseEntity<ApiResponse<?>> handleDomainException(DomainException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(ex.getMessage()));
    }

    /** Bean Validation → 400 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<?>> handleValidationException(
            MethodArgumentNotValidException ex) {

        String errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.fail(errors));
    }

    /** Catch-all → 500 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGenericException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.fail("Lỗi hệ thống, vui lòng thử lại sau"));
    }
}