package com.qrattendance.system.models;

import java.io.Serializable;

/**
 * Model class representing a detailed Attendance Record for student view
 * Fields:
 * - studentId: Reference to Student
 * - studentName: Student's full name
 * - date: Date of attendance
 * - timeIn: Time when attendance was marked
 * - status: Present/Late/Absent
 * - teacherId: User ID of the teacher who marked attendance
 */
public class AttendanceRecord implements Serializable {
    private String attendanceId;
    private String studentId;
    private String studentName;
    private String date; // Format: yyyy-MM-dd
    private String timeIn; // Format: hh:mm a
    private String status; // "present", "late", "absent"
    private String teacherId;
    private long scannedAt; // Timestamp in milliseconds

    // Default constructor for Firebase
    public AttendanceRecord() {
    }

    // Constructor with essential fields
    public AttendanceRecord(String attendanceId, String studentId, String studentName,
                            String date, String timeIn, String status) {
        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.date = date;
        this.timeIn = timeIn;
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

    public String getTimeIn() {
        return timeIn;
    }

    public void setTimeIn(String timeIn) {
        this.timeIn = timeIn;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }

    public long getScannedAt() {
        return scannedAt;
    }

    public void setScannedAt(long scannedAt) {
        this.scannedAt = scannedAt;
    }

    @Override
    public String toString() {
        return "AttendanceRecord{" +
                "attendanceId='" + attendanceId + '\'' +
                ", studentId='" + studentId + '\'' +
                ", studentName='" + studentName + '\'' +
                ", date='" + date + '\'' +
                ", timeIn='" + timeIn + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}