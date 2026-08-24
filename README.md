# 🔐 Security & Authentication System

A complete Spring Security implementation with JWT authentication, role-based access control, fine-grained permissions, refresh tokens, and comprehensive security features.

## ✨ Features

### Day 1 - Spring Security Foundation
- ✅ Spring Security dependency with JWT library
- ✅ SecurityFilterChain and AuthenticationManager
- ✅ User entity with BCrypt password hashing
- ✅ UserDetails and UserDetailsService implementation
- ✅ Custom AuthenticationProvider

### Day 2 - JWT Authentication
- ✅ JWT generation and validation
- ✅ Registration and login endpoints
- ✅ JWT authentication filter
- ✅ Stateless session management

### Day 3 - Refresh Tokens
- ✅ Refresh token entity with database storage
- ✅ Token rotation and reuse detection
- ✅ Logout functionality
- ✅ JWT secret in environment variables

### Day 4 - Roles & Permissions
- ✅ ROLE_ADMIN, ROLE_INSTRUCTOR, ROLE_STUDENT
- ✅ Fine-grained permissions (STUDENT_READ, COURSE_CREATE, etc.)
- ✅ @PreAuthorize method-level security
- ✅ Ownership checks and endpoint security

### Day 5 - Advanced Security
- ✅ CORS configuration
- ✅ Password policies and strength validation
- ✅ Account locking after failed attempts
- ✅ Security headers configuration

### Day 6 - Swagger & API Documentation
- ✅ Springdoc OpenAPI integration
- ✅ JWT Bearer Authentication in Swagger
- ✅ Documented public and protected endpoints

### Day 7 - Security Testing
- ✅ JwtService and UserDetailsService tests
- ✅ Registration, login, and protected endpoint tests
- ✅ 401 Unauthorized and 403 Forbidden tests
- ✅ Role-based access tests
- ✅ @WithMockUser and @WithUserDetails
- ✅ Testcontainers integration

### Day 8 - Security Auditing & Logging
- ✅ CreatedBy and UpdatedBy auditing
- ✅ AuditorAware capturing current user
- ✅ Request logging with password masking
- ✅ Failed login and unauthorized access logging

### Day 9 - Production Configuration
- ✅ application-prod.yml with environment variables
- ✅ CORS and security headers review
- ✅ JWT expiration and refresh token rotation review

## 🛠️ Technology Stack

| Technology | Version |
|------------|---------|
| Java | 21 |
| Spring Boot | 4.1.1 |
| Spring Security | 6.x |
| JWT (JJWT) | 0.12.6 |
| MySQL | 8.0+ |
| Hibernate | 7.4.5 |
| Maven | 3.8+ |
| Lombok | 1.18.46 |
| Swagger/OpenAPI | 2.6.0 |

## 🚀 Getting Started

### Prerequisites

- JDK 21+
- MySQL 8.0+
- Maven 3.8+

