package com.turnbased.auth.controller;

import com.turnbased.auth.dto.LoginRequest;
import com.turnbased.auth.dto.RegisterRequest;
import com.turnbased.auth.dto.UserResponse;
import com.turnbased.auth.model.User;
import com.turnbased.auth.service.AuthService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Authentication endpoints
 * Handles registration, login, logout, and session validation
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    /**
     * Register a new user
     */
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody RegisterRequest request) {
        User user = authService.register(request.getUsername(), request.getPassword());
        return ResponseEntity.ok(new UserResponse(user.getId().toString(), user.getUsername()));
    }
    
    /**
     * Login and create a session
     * Spring Session will automatically create a session in Redis
     */
    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestBody LoginRequest request, HttpSession session) {
        User user = authService.validateCredentials(request.getUsername(), request.getPassword());
        
        // Store user ID in session
        session.setAttribute("userId", user.getId().toString());
        session.setAttribute("username", user.getUsername());
        
        return ResponseEntity.ok(new UserResponse(user.getId().toString(), user.getUsername()));
    }
    
    /**
     * Logout and invalidate session
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok().build();
    }
    
    /**
     * Get current user from session
     * Used by API Gateway to validate sessions
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(HttpSession session) {
        String userId = (String) session.getAttribute("userId");
        String username = (String) session.getAttribute("username");
        
        if (userId == null) {
            return ResponseEntity.status(401).build();
        }
        
        return ResponseEntity.ok(new UserResponse(userId, username));
    }
    
}

