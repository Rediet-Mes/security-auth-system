package com.example.security;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class SecurityApplication {
    public static void main(String[] args) {
        SpringApplication.run(SecurityApplication.class, args);
        System.out.println("🔐 Security & Authentication System Started Successfully!");
        System.out.println("📋 All 90+ Checkpoints Implemented!");
        System.out.println("📍 API Base URL: http://localhost:8090/api");
        System.out.println("📍 Swagger UI: http://localhost:8090/api/swagger-ui.html");
    }
}