package com.qrattendance.system.models;

import java.io.Serializable;

/**
 * Model class representing a Student
 * Fields comply with Firestore document structure:
 * - studentId: Unique identifier for student
 * - firstName: Student's first name
 * - lastName: Student's last name
 * - fullName: Computed full name (firstName + lastName)
 * - gradeLevel: Grade level (e.g., Grade 10)
 * - section: Section/Division
 * - parentName: Parent's full name
 * - parentContact: Parent's phone number
 * - parentEmail: Parent's email address
 * - address: Student's home address
 * - qrCodeValue: QR code unique value (format: STU<studentId>)
 * - status: Student status (active/inactive)
 * - createdAt: Timestamp when record was created
 * - updatedAt: Timestamp when record was last updated
 */
public class Student implements Serializable {
    private String studentId;
    private String firstName;
    private String lastName;
    private String fullName;
    private String gradeLevel;
    private String section;
    private String parentName;
    private String parentContact;
    private String parentEmail;
    private String address;
    private String qrCodeValue;
    private String status; // "active" or "inactive"
    private long createdAt;
    private long updatedAt;

    // Default constructor for Firebase
    public Student() {
    }

    // Constructor with all required fields
    public Student(String studentId, String firstName, String lastName, String gradeLevel,
                   String section, String parentName, String parentContact, String parentEmail,
                   String address, String qrCodeValue) {
        this.studentId = studentId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.fullName = firstName + " " + lastName;
        this.gradeLevel = gradeLevel;
        this.section = section;
        this.parentName = parentName;
        this.parentContact = parentContact;
        this.parentEmail = parentEmail;
        this.address = address;
        this.qrCodeValue = qrCodeValue;
        this.status = "active";
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
        this.fullName = firstName + " " + (lastName != null ? lastName : "");
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
        this.fullName = (firstName != null ? firstName : "") + " " + lastName;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getGradeLevel() {
        return gradeLevel;
    }

    public void setGradeLevel(String gradeLevel) {
        this.gradeLevel = gradeLevel;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }

    public String getParentName() {
        return parentName;
    }

    public void setParentName(String parentName) {
        this.parentName = parentName;
    }

    public String getParentContact() {
        return parentContact;
    }

    public void setParentContact(String parentContact) {
        this.parentContact = parentContact;
    }

    public String getParentEmail() {
        return parentEmail;
    }

    public void setParentEmail(String parentEmail) {
        this.parentEmail = parentEmail;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getQrCodeValue() {
        return qrCodeValue;
    }

    public void setQrCodeValue(String qrCodeValue) {
        this.qrCodeValue = qrCodeValue;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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

    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", fullName='" + fullName + '\'' +
                ", gradeLevel='" + gradeLevel + '\'' +
                ", section='" + section + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}