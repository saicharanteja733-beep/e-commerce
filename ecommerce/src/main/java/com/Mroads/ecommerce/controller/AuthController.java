package com.Mroads.ecommerce.controller;


import com.Mroads.ecommerce.dto.AuthRequest;
import com.Mroads.ecommerce.dto.AuthResponse;
import com.Mroads.ecommerce.dto.RegisterRequest;
import com.Mroads.ecommerce.service.AuthService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	
	 @Autowired
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        return authService.login(request);
    }
    @GetMapping("/test")
    public String test() {
        return "Auth endpoints are working! ";
    }

    // Health check
    @GetMapping("/health")
    public String health() {
        return "Auth service is healthy! ";
    }
}
