
SET FOREIGN_KEY_CHECKS = 0;

-- Delete existing data in correct order
DELETE FROM user_roles;
DELETE FROM role_permissions;
DELETE FROM users;
DELETE FROM roles;
DELETE FROM permissions;

-- Reset auto-increment counters
ALTER TABLE users AUTO_INCREMENT = 1;
ALTER TABLE roles AUTO_INCREMENT = 1;
ALTER TABLE permissions AUTO_INCREMENT = 1;
ALTER TABLE refresh_tokens AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;


SET FOREIGN_KEY_CHECKS = 0;

INSERT INTO permissions (name, description, created_at, created_by, version)
VALUES
    ('STUDENT_READ', 'Can read student information', NOW(), 'system', 0),
    ('STUDENT_WRITE', 'Can create student information', NOW(), 'system', 0),
    ('STUDENT_UPDATE', 'Can update student information', NOW(), 'system', 0),
    ('STUDENT_DELETE', 'Can delete student information', NOW(), 'system', 0),
    ('COURSE_READ', 'Can read course information', NOW(), 'system', 0),
    ('COURSE_CREATE', 'Can create courses', NOW(), 'system', 0),
    ('COURSE_UPDATE', 'Can update courses', NOW(), 'system', 0),
    ('COURSE_DELETE', 'Can delete courses', NOW(), 'system', 0),
    ('USER_READ', 'Can read user information', NOW(), 'system', 0),
    ('USER_CREATE', 'Can create users', NOW(), 'system', 0),
    ('USER_UPDATE', 'Can update users', NOW(), 'system', 0),
    ('USER_DELETE', 'Can delete users', NOW(), 'system', 0);

INSERT INTO roles (name, description, created_at, created_by, version)
VALUES
    ('ADMIN', 'Administrator with full access', NOW(), 'system', 0),
    ('INSTRUCTOR', 'Instructor with course management access', NOW(), 'system', 0),
    ('STUDENT', 'Student with read-only access', NOW(), 'system', 0);

-- Assign permissions to roles
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'ADMIN';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'INSTRUCTOR'
  AND p.name IN ('COURSE_READ', 'COURSE_CREATE', 'COURSE_UPDATE', 'STUDENT_READ');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'STUDENT'
  AND p.name IN ('STUDENT_READ', 'COURSE_READ');

-- Insert Users
INSERT INTO users (
    username, email, password, first_name, last_name,
    phone_number, enabled, account_non_locked, failed_login_attempts,
    created_at, created_by, version
)
VALUES
    ('admin', 'admin@example.com', '$2a$12$VnJKsMSwqP1mSWjxhbwq8.f3pPzjdaRVi8MFIortiMnt8A6kA1h7W',
     'Admin', 'User', '+1234567890', 1, 1, 0, NOW(), 'system', 0),
    ('instructor', 'instructor@example.com', '$2a$12$VnJKsMSwqP1mSWjxhbwq8.f3pPzjdaRVi8MFIortiMnt8A6kA1h7W',
     'Instructor', 'User', '+1234567891', 1, 1, 0, NOW(), 'system', 0),
    ('student', 'student@example.com', '$2a$12$VnJKsMSwqP1mSWjxhbwq8.f3pPzjdaRVi8MFIortiMnt8A6kA1h7W',
     'Student', 'User', '+1234567892', 1, 1, 0, NOW(), 'system', 0),
    ('john_doe', 'john@example.com', '$2a$12$VnJKsMSwqP1mSWjxhbwq8.f3pPzjdaRVi8MFIortiMnt8A6kA1h7W',
     'John', 'Doe', '+1234567893', 1, 1, 0, NOW(), 'system', 0),
    ('jane_smith', 'jane@example.com', '$2a$12$VnJKsMSwqP1mSWjxhbwq8.f3pPzjdaRVi8MFIortiMnt8A6kA1h7W',
     'Jane', 'Smith', '+1234567894', 1, 1, 0, NOW(), 'system', 0);

-- Assign roles to users
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ADMIN';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'instructor' AND r.name = 'INSTRUCTOR';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'student' AND r.name = 'STUDENT';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'john_doe' AND r.name = 'STUDENT';

INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'jane_smith' AND r.name = 'INSTRUCTOR';

SET FOREIGN_KEY_CHECKS = 1;

-- Verification
SELECT '========================================' AS '';
SELECT '✅ DATA INSERTION COMPLETE!' AS '';
SELECT '========================================' AS '';
SELECT CONCAT('📊 Users: ', COUNT(*)) AS 'Summary' FROM users;
SELECT CONCAT('📊 Roles: ', COUNT(*)) AS 'Summary' FROM roles;
SELECT CONCAT('📊 Permissions: ', COUNT(*)) AS 'Summary' FROM permissions;