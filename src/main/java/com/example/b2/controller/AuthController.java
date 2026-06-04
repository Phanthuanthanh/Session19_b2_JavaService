package com.example.b2.controller;

import com.example.b2.service.SecureTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final SecureTokenService tokenService;

    @PostMapping("/mock-login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String username = request.get("email");
        String accessToken = tokenService.generateAccessToken(username);
        return ResponseEntity.ok(Map.of("accessToken", accessToken));
    }

    @PostMapping("/verify-token")
    public ResponseEntity<?> verifyToken(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        boolean isValid = tokenService.validateToken(token);
        if (isValid) {
            return ResponseEntity.ok(Map.of("message", "Token hop le va an toan!"));
        } else {
            return ResponseEntity.status(401).body(Map.of("message", "Token gia mao hoac da het han!"));
        }
    }
}