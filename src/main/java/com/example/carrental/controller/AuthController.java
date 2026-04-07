package com.example.carrental.controller;

import com.example.carrental.dto.ApiResponse;
import com.example.carrental.dto.JwtResponse;
import com.example.carrental.dto.UserRegisterRequest;
import com.example.carrental.dto.LoginRequest;
import com.example.carrental.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<JwtResponse>> register(@Valid @RequestBody UserRegisterRequest request) {
        JwtResponse jwtResponse = userService.register(request);
        return ResponseEntity.ok(ApiResponse.success("User registered successfully", jwtResponse));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtResponse>> login(@Valid @RequestBody LoginRequest request) {
        JwtResponse jwtResponse = userService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", jwtResponse));
    }
}
