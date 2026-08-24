package com.example.security;

import org.springframework.boot.SpringApplication;

public class TestSecurityAuthSystemApplication {

    public static void main(String[] args) {
        SpringApplication.from(SecurityApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
