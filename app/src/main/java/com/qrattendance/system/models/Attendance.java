package com.qrattendance.system.models;

import java.io.Serializable;

/**
 * Model class representing Attendance Record
 * Fields:
 * - attendanceId: Unique identifier for attendance record
 * - studentId: Reference to Student
 * - date: Date of attendance
 * - status: Present/Late/Absent
 * - scannedAt: Timestamp when QR was scanned
 */
public class Attendance implements Serializable {
    private String attendanceId;
    private String studentId;
    private String studentName;
    private String date; // Format: yyyy-MM-dd
    private String status; // "present", "late", "absent"
    private long scannedAt; // Timestamp in milliseconds
    private String checkedInBy; // User ID who checked the attendance

    // Default constructor for Firebase
    public Attendance() {
    }

    // Constructor with essential fields
    public Attendance(String attendanceId, String studentId, String studentName,
                      String date, String status) {
        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.date = date;
        this.status = status;
        this.scannedAt = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(String attendanceId) {
        this.attendanceId = attendanceId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getScannedAt() {
        return scannedAt;
    }

    public void setScannedAt(long scannedAt) {
        this.scannedAt = scannedAt;
    }

    public String getCheckedInBy() {
        return checkedInBy;
    }

    public void setCheckedInBy(String checkedInBy) {
        this.checkedInBy = checkedInBy;
    }

    @Override
    public String toString() {
        return "Attendance{" +
                "attendanceId='" + attendanceId + '\'' +
                ", studentId='" + studentId + '\'' +
                ", studentName='" + studentName + '\'' +
                ", date='" + date + '\'' +
                ", status='" + status + '\'' +
                ", scannedAt=" + scannedAt +
                '}';
    }
}
