package com.nyayAi.nyay.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.nyayAi.nyay.dto.ApiResponse;
import com.nyayAi.nyay.dto.AuthDto;
import com.nyayAi.nyay.entity.User;
import com.nyayAi.nyay.service.AuthService;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication", description = "Register, Login, Token APIs")
public class AuthController {

    @Autowired private AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Register a new user (Citizen, Lawyer, Judge, Mediator)")
    public ResponseEntity<ApiResponse<String>> register(@Valid @RequestBody AuthDto.RegisterRequest request) {
        User user = authService.register(request);
        return ResponseEntity.ok(ApiResponse.success("User registered successfully: " + user.getUsername(), null));
    }

    @PostMapping("/login")
    @Operation(summary = "Login and get JWT token")
    public ResponseEntity<ApiResponse<AuthDto.JwtResponse>> login(@Valid @RequestBody AuthDto.LoginRequest request) {
        AuthDto.JwtResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }
}
