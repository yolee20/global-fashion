package com.fashion.user.controller;

import com.fashion.common.result.R;
import com.fashion.user.dto.request.LoginRequest;
import com.fashion.user.dto.request.RegisterRequest;
import com.fashion.user.dto.request.UpdateUserRequest;
import com.fashion.user.dto.response.AuthResponse;
import com.fashion.user.dto.response.UserResponse;
import com.fashion.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "认证接口", description = "用户注册、登录、登出")
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "注册新用户")
    @ResponseStatus(HttpStatus.CREATED)
    public R<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return R.ok("注册成功", userService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户登录获取Token")
    public R<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return R.ok("登录成功", userService.login(request));
    }

    @PostMapping("/logout")
    @Operation(summary = "用户登出", description = "使当前Token失效")
    public R<Void> logout(@Parameter(description = "Authorization Bearer Token") @RequestHeader("Authorization") String token) {
        if (token != null && token.startsWith("Bearer ")) {
            userService.logout(token.substring(7));
        }
        return R.ok("登出成功", null);
    }

    @GetMapping("/user/info")
    @Operation(summary = "获取用户信息", description = "获取当前登录用户信息")
    public R<UserResponse> getUserInfo(@Parameter(description = "用户ID") @RequestAttribute("userId") Long userId) {
        return R.ok(userService.getUserInfo(userId));
    }

    @PutMapping("/user/info")
    @Operation(summary = "更新用户信息", description = "更新当前用户信息")
    public R<UserResponse> updateUserInfo(
            @Parameter(description = "用户ID") @RequestAttribute("userId") Long userId,
            @Valid @RequestBody UpdateUserRequest request) {
        return R.ok(userService.updateUserInfo(userId, request));
    }
}