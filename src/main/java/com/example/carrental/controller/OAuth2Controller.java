package com.example.carrental.controller;

import com.example.carrental.dto.ApiResponse;
import com.example.carrental.dto.JwtResponse;
import com.example.carrental.service.OAuth2Service;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/social")
@RequiredArgsConstructor
public class OAuth2Controller {

    private final OAuth2Service oAuth2Service;

    @PostMapping("/google")
    public ResponseEntity<ApiResponse<JwtResponse>> googleLogin(@RequestParam String code) {
        JwtResponse jwt = oAuth2Service.socialLogin("google", code);
        return ResponseEntity.ok(ApiResponse.success("Google login success", jwt));
    }

    @PostMapping("/facebook")
    public ResponseEntity<ApiResponse<JwtResponse>> facebookLogin(@RequestParam String code) {
        JwtResponse jwt = oAuth2Service.socialLogin("facebook", code);
        return ResponseEntity.ok(ApiResponse.success("Facebook login success", jwt));
    }

    @PostMapping("/apple")
    public ResponseEntity<ApiResponse<JwtResponse>> appleLogin(@RequestParam String code) {
        JwtResponse jwt = oAuth2Service.socialLogin("apple", code);
        return ResponseEntity.ok(ApiResponse.success("Apple login success", jwt));
    }
}
