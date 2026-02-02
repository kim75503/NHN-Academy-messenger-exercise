package com.nhnacademy.auth.controller;

import com.nhnacademy.DTO.LoginRequest;
import com.nhnacademy.DTO.LoginResponse;
import com.nhnacademy.DTO.MeResponse;
import com.nhnacademy.auth.service.AuthService;
import com.nhnacademy.auth.store.TokenStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class AuthController {

    private final AuthService authService;
    private final TokenStore tokenStore;

    public AuthController(AuthService authService, TokenStore tokenStore) {
        this.authService = authService;
        this.tokenStore = tokenStore;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        if (req.getUserId() == null || req.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        if (!authService.validate(req.getUserId(), req.getPassword())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        String token = UUID.randomUUID().toString();
        tokenStore.put(token, req.getUserId());

        return ResponseEntity.ok(new LoginResponse("Welcome!", token));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(@RequestHeader(value = "Authorization", required = false) String authorization) {
        String token = extractBearerToken(authorization);
        if (token == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        String userId = tokenStore.getUserId(token);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        return ResponseEntity.ok(new MeResponse(userId));
    }

    private String extractBearerToken(String authorization) {
        if (authorization == null) return null;
        String prefix = "Bearer ";
        if (!authorization.startsWith(prefix)) return null;
        String token = authorization.substring(prefix.length()).trim();
        return token.isBlank() ? null : token;
    }
}
