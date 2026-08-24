package com.example.security.security;

public class Permissions {
    // Student permissions
    public static final String STUDENT_READ = "STUDENT_READ";
    public static final String STUDENT_WRITE = "STUDENT_WRITE";
    public static final String STUDENT_UPDATE = "STUDENT_UPDATE";
    public static final String STUDENT_DELETE = "STUDENT_DELETE";

    // Course permissions
    public static final String COURSE_READ = "COURSE_READ";
    public static final String COURSE_CREATE = "COURSE_CREATE";
    public static final String COURSE_UPDATE = "COURSE_UPDATE";
    public static final String COURSE_DELETE = "COURSE_DELETE";

    // User permissions
    public static final String USER_READ = "USER_READ";
    public static final String USER_CREATE = "USER_CREATE";
    public static final String USER_UPDATE = "USER_UPDATE";
    public static final String USER_DELETE = "USER_DELETE";

    private Permissions() {}
}