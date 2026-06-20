package com.example.lang.controller;

import com.example.lang.dto.ApiResponse;
import com.example.lang.dto.LoginRequest;
import com.example.lang.dto.RegisterRequest;
import com.example.lang.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器。
 * <p>提供注册和登录接口，返回 JWT token 供后续请求认证使用。</p>
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 用户注册。
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ApiResponse<?> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    /**
     * 用户登录。
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ApiResponse<?> login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
