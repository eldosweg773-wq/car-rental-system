package com.example.carrental.service;

import com.example.carrental.dto.UserRegisterRequest;
import com.example.carrental.dto.LoginRequest;
import com.example.carrental.dto.JwtResponse;

public interface UserService {
    JwtResponse register(UserRegisterRequest request);
    JwtResponse login(LoginRequest request);
}
