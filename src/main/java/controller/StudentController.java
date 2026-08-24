package com.example.security.controller;

import com.example.security.dto.ApiResponse;
import com.example.security.security.Permissions;
import com.example.security.security.Roles;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/student")
public class StudentController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('" + Roles.STUDENT + "')")
    public ApiResponse<String> studentDashboard(HttpServletRequest request) {
        return ApiResponse.success(
                "Welcome to Student Dashboard",
                "Student dashboard accessed",
                request.getRequestURI()
        );
    }

    @GetMapping("/courses")
    @PreAuthorize("hasAuthority('" + Permissions.COURSE_READ + "')")
    public ApiResponse<String> viewCourses(HttpServletRequest request) {
        return ApiResponse.success(
                "List of enrolled courses",
                "Courses viewed",
                request.getRequestURI()
        );
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('" + Roles.STUDENT + "')")
    public ApiResponse<String> viewProfile(HttpServletRequest request) {
        return ApiResponse.success(
                "Student profile information",
                "Profile viewed",
                request.getRequestURI()
        );
    }
}