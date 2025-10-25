package com.Mroads.ecommerce.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/test")
public class TestController {
    @GetMapping("/status")
    public String getStatus() {
        
        System.out.println("✅ TestController: /api/test/status called");
        return "E-Commerce Backend is running successfully! 🚀";
    }
}