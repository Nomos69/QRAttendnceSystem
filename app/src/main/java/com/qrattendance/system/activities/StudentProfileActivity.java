package com.qrattendance.system.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.qrattendance.system.R;
import com.qrattendance.system.models.Student;
import com.qrattendance.system.repositories.StudentRepository;

import java.util.Map;

/**
 * StudentProfileActivity - Display student profile with attendance statistics.
 *
 * Features:
 * - Display student information (name, ID, grade, section, address)
 * - Display parent/guardian information
 * - Show attendance statistics (present, late, absent counts)
 * - Navigation to attendance history and QR code display
 */
public class StudentProfileActivity extends AppCompatActivity {

    private TextView studentInitialsText;
    private TextView profileStudentName;
    private TextView profileStudentId;
    private TextView presentCountText;
    private TextView lateCountText;
    private TextView absentCountText;
    private TextView profileGradeLevel;
    private TextView profileSection;
    private TextView profileAddress;
    private TextView profileParentName;
    private TextView profileParentContact;
    private TextView profileParentEmail;
    private MaterialButton viewHistoryButton;
    private MaterialButton showQRButton;

    private StudentRepository studentRepository;
    private String studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);

        // Initialize Repository
        studentRepository = new StudentRepository();

        // Set up Toolbar with back navigation
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize Views
        studentInitialsText = findViewById(R.id.studentInitialsText);
        profileStudentName = findViewById(R.id.profileStudentName);
        profileStudentId = findViewById(R.id.profileStudentId);
        presentCountText = findViewById(R.id.presentCountText);
        lateCountText = findViewById(R.id.lateCountText);
        absentCountText = findViewById(R.id.absentCountText);
        profileGradeLevel = findViewById(R.id.profileGradeLevel);
        profileSection = findViewById(R.id.profileSection);
        profileAddress = findViewById(R.id.profileAddress);
        profileParentName = findViewById(R.id.profileParentName);
        profileParentContact = findViewById(R.id.profileParentContact);
        profileParentEmail = findViewById(R.id.profileParentEmail);
        viewHistoryButton = findViewById(R.id.viewHistoryButton);
        showQRButton = findViewById(R.id.showQRButton);

        setTitle("Student Profile");

        // Get student ID from intent
        studentId = getIntent().getStringExtra("studentId");
        if (studentId == null || studentId.isEmpty()) {
            Toast.makeText(this, "No student specified", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Load student data
        loadStudentProfile();

        // View History Button
        viewHistoryButton.setOnClickListener(v -> {
            Intent intent = new Intent(StudentProfileActivity.this, StudentAttendanceHistoryActivity.class);
            intent.putExtra("studentId", studentId);
            intent.putExtra("studentName", profileStudentName.getText().toString());
            startActivity(intent);
        });

        // Show QR Button
        showQRButton.setOnClickListener(v -> {
            loadStudentForQR();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    /**
     * Load student profile data from Firestore.
     */
    private void loadStudentProfile() {
        studentRepository.getStudent(studentId)
                .addOnSuccessListener(documentSnapshot -> {
                    if (!documentSnapshot.exists()) {
                        Toast.makeText(StudentProfileActivity.this,
                                "Student not found", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    Student student = documentSnapshot.toObject(Student.class);
                    if (student == null) {
                        Toast.makeText(StudentProfileActivity.this,
                                "Failed to load student data", Toast.LENGTH_SHORT).show();
                        finish();
                        return;
                    }

                    // Set student info
                    String fullName = student.getFullName() != null ? student.getFullName() : "N/A";
                    profileStudentName.setText(fullName);
                    profileStudentId.setText("ID: " + (student.getStudentId() != null ? student.getStudentId() : "N/A"));

                    // Set initials
                    String initials = getInitials(fullName);
                    studentInitialsText.setText(initials);

                    // Set grade and section
                    profileGradeLevel.setText(student.getGradeLevel() != null ? student.getGradeLevel() : "N/A");
                    profileSection.setText(student.getSection() != null ? student.getSection() : "N/A");
                    profileAddress.setText(student.getAddress() != null ? student.getAddress() : "N/A");

                    // Set parent info
                    profileParentName.setText(student.getParentName() != null ? student.getParentName() : "N/A");
                    profileParentContact.setText(student.getParentContact() != null ? student.getParentContact() : "N/A");
                    profileParentEmail.setText(student.getParentEmail() != null ? student.getParentEmail() : "N/A");

                    // Load attendance statistics
                    loadAttendanceStats();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(StudentProfileActivity.this,
                            "Failed to load profile: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    finish();
                });
    }

    /**
     * Load and display attendance statistics.
     */
    private void loadAttendanceStats() {
        studentRepository.getAttendanceStats(studentId)
                .addOnSuccessListener(stats -> {
                    presentCountText.setText(String.valueOf(stats.getOrDefault("present", 0)));
                    lateCountText.setText(String.valueOf(stats.getOrDefault("late", 0)));
                    absentCountText.setText(String.valueOf(stats.getOrDefault("absent", 0)));
                })
                .addOnFailureListener(e -> {
                    // Stats failed to load, show zeros
                    presentCountText.setText("0");
                    lateCountText.setText("0");
                    absentCountText.setText("0");
                });
    }

    /**
     * Load student and navigate to QR display.
     */
    private void loadStudentForQR() {
        studentRepository.getStudent(studentId)
                .addOnSuccessListener(documentSnapshot -> {
                    Student student = documentSnapshot.toObject(Student.class);
                    if (student != null && student.getQrCodeValue() != null) {
                        Intent intent = new Intent(StudentProfileActivity.this, StudentQRActivity.class);
                        intent.putExtra("studentId", student.getStudentId());
                        intent.putExtra("firstName", student.getFirstName() != null ? student.getFirstName() : "");
                        intent.putExtra("lastName", student.getLastName() != null ? student.getLastName() : "");
                        intent.putExtra("qrCodeValue", student.getQrCodeValue());
                        intent.putExtra("isAdminView", true);
                        startActivity(intent);
                    } else {
                        Toast.makeText(this, "QR code not available", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load QR: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    /**
     * Extract initials from a full name.
     */
    private String getInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "?";
        }
        String[] parts = fullName.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (String part : parts) {
            if (part.length() > 0) {
                initials.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return initials.length() > 2 ? initials.substring(0, 2) : initials.toString();
    }
}