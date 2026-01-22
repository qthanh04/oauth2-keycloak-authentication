package com.tool.oauth2keycloakauthentication.controller;

import com.tool.oauth2keycloakauthentication.dto.auth.LoginRequest;
import com.tool.oauth2keycloakauthentication.dto.auth.LoginResponse;
import com.tool.oauth2keycloakauthentication.dto.auth.LogoutRequest;
import com.tool.oauth2keycloakauthentication.service.KeycloakService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final KeycloakService keycloakService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = keycloakService.login(request.getUsername(), request.getPassword());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(@Valid @RequestBody LogoutRequest request) {
        keycloakService.logout(request.getRefreshToken());
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refreshToken(@Valid @RequestBody LogoutRequest request) {
        LoginResponse response = keycloakService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(response);
    }
}
