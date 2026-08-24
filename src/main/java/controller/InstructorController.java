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
@RequestMapping("/instructor")
public class InstructorController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('" + Roles.INSTRUCTOR + "')")
    public ApiResponse<String> instructorDashboard(HttpServletRequest request) {
        return ApiResponse.success(
                "Welcome to Instructor Dashboard",
                "Instructor dashboard accessed",
                request.getRequestURI()
        );
    }

    @GetMapping("/courses")
    @PreAuthorize("hasAuthority('" + Permissions.COURSE_READ + "')")
    public ApiResponse<String> getCourses(HttpServletRequest request) {
        return ApiResponse.success(
                "List of courses for instructors",
                "Courses retrieved",
                request.getRequestURI()
        );
    }

    @GetMapping("/courses/create")
    @PreAuthorize("hasAuthority('" + Permissions.COURSE_CREATE + "')")
    public ApiResponse<String> createCourse(HttpServletRequest request) {
        return ApiResponse.success(
                "Course creation page",
                "Course creation accessed",
                request.getRequestURI()
        );
    }
}