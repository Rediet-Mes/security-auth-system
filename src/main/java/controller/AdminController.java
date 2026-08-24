package com.example.security.controller;

import com.example.security.dto.ApiResponse;
import com.example.security.entity.User;
import com.example.security.repository.UserRepository;
import com.example.security.security.Permissions;
import com.example.security.security.Roles;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserRepository userRepository;

    @GetMapping("/users")
    @PreAuthorize("hasRole('" + Roles.ADMIN + "')")
    public ApiResponse<List<User>> getAllUsers(HttpServletRequest request) {
        List<User> users = userRepository.findAll();
        return ApiResponse.success(users, "Users retrieved successfully", request.getRequestURI());
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasRole('" + Roles.ADMIN + "')")
    public ApiResponse<User> getUserById(@PathVariable Long id, HttpServletRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ApiResponse.success(user, "User retrieved successfully", request.getRequestURI());
    }

    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasAuthority('" + Permissions.USER_DELETE + "')")
    public ApiResponse<Void> deleteUser(@PathVariable Long id, HttpServletRequest request) {
        userRepository.deleteById(id);
        return ApiResponse.success(null, "User deleted successfully", request.getRequestURI());
    }

    @PatchMapping("/users/{id}/enable")
    @PreAuthorize("hasRole('" + Roles.ADMIN + "')")
    public ApiResponse<User> enableUser(@PathVariable Long id, HttpServletRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setEnabled(true);
        userRepository.save(user);
        return ApiResponse.success(user, "User enabled successfully", request.getRequestURI());
    }

    @PatchMapping("/users/{id}/disable")
    @PreAuthorize("hasRole('" + Roles.ADMIN + "')")
    public ApiResponse<User> disableUser(@PathVariable Long id, HttpServletRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setEnabled(false);
        userRepository.save(user);
        return ApiResponse.success(user, "User disabled successfully", request.getRequestURI());
    }
}