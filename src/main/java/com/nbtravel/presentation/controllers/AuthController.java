package com.nbtravel.presentation.controllers;

import com.nbtravel.application.dtos.LoginCommand;
import com.nbtravel.application.dtos.RegisterCollaboratorCommand;
import com.nbtravel.application.use_cases.LoginUseCase;
import com.nbtravel.application.use_cases.RegisterCollaboratorUseCase;
import com.nbtravel.presentation.dtos.ApiResponse;
import com.nbtravel.presentation.dtos.LoginRequest;
import com.nbtravel.presentation.dtos.RegisterCollaboratorRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller: Auth
 * - POST /api/v1/auth/register  → Đăng ký CTV
 * - POST /api/v1/auth/login     → Đăng nhập
 */
@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegisterCollaboratorUseCase registerCollaboratorUseCase;
    private final LoginUseCase                loginUseCase;

    public AuthController(RegisterCollaboratorUseCase registerCollaboratorUseCase,
                          LoginUseCase loginUseCase) {
        this.registerCollaboratorUseCase = registerCollaboratorUseCase;
        this.loginUseCase                = loginUseCase;
    }

    /**
     * POST /api/v1/auth/register
     *
     * Request:  { fullName, email, password, phoneNumber }
     * Response 201: { success, message, data: { userId, email, fullName, status } }
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(
            @Valid @RequestBody RegisterCollaboratorRequest request) {

        var command = new RegisterCollaboratorCommand(
                request.fullName(),
                request.email(),
                request.password(),
                request.phoneNumber()
        );

        var result = registerCollaboratorUseCase.execute(command);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.ok(result.message(), result));
    }

    /**
     * POST /api/v1/auth/login
     *
     * Request:  { email, password }
     * Response 200:
     * {
     *   "success": true,
     *   "message": "Đăng nhập thành công",
     *   "data": {
     *     "accessToken": "eyJ...",
     *     "tokenType": "Bearer",
     *     "expiresIn": 86400000,
     *     "fullName": "Nguyễn Văn A",
     *     "email": "nguyenvana@gmail.com",
     *     "role": "COLLABORATOR"
     *   }
     * }
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(
            @Valid @RequestBody LoginRequest request) {

        var command = new LoginCommand(
                request.email(),
                request.password()
        );

        var result = loginUseCase.execute(command);

        return ResponseEntity.ok(
                ApiResponse.ok("Đăng nhập thành công", result)
        );
    }
}