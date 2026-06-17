package com.qrattendance.system.models;

import java.io.Serializable;

/**
 * Model class representing an App User (Admin/Teacher/Student)
 * Fields:
 * - userId: Firebase Auth UID
 * - email: User's email
 * - displayName: User's display name
 * - role: User's role ("admin", "teacher", or "student")
 * - createdAt: Timestamp when the user document was created
 */
public class User implements Serializable {
    private String userId;
    private String email;
    private String displayName;
    private String role; // "admin", "teacher", or "student"
    private long createdAt;
    private long updatedAt;

    // Default constructor for Firebase
    public User() {
    }

    // Constructor with essential fields
    public User(String userId, String email, String role) {
        this.userId = userId;
        this.email = email;
        this.role = role;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    // Constructor with all fields
    public User(String userId, String email, String displayName, String role) {
        this.userId = userId;
        this.email = email;
        this.displayName = displayName;
        this.role = role;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }

    /**
     * Check if this user is an admin.
     */
    public boolean isAdmin() {
        return "admin".equals(role);
    }

    /**
     * Check if this user is a teacher.
     */
    public boolean isTeacher() {
        return "teacher".equals(role);
    }

    /**
     * Check if this user is a student.
     */
    public boolean isStudent() {
        return "student".equals(role);
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", email='" + email + '\'' +
                ", displayName='" + displayName + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}