package com.qrattendance.system.activities;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.qrattendance.system.R;
import com.qrattendance.system.repositories.StudentRepository;
import com.qrattendance.system.utils.RoleHelper;

import java.util.Map;

/**
 * StudentDashboardActivity - Dashboard for students.
 *
 * Features:
 * - View personal attendance statistics (present, late, absent counts)
 * - View profile
 * - View personal QR code
 * - View own attendance history
 *
 * Students cannot:
 * - Scan attendance QR codes
 * - Edit student records
 * - View other students' data
 * - Access admin/teacher dashboards
 */
public class StudentDashboardActivity extends AppCompatActivity {

    private TextView presentCountText;
    private TextView lateCountText;
    private TextView absentCountText;

    private MaterialCardView myProfileCard;
    private MaterialCardView myQRCard;
    private MaterialCardView attendanceHistoryCard;

    private MaterialToolbar toolbar;
    private TextView logoutButton;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseFirestore;
    private RoleHelper roleHelper;
    private StudentRepository studentRepository;

    private String currentStudentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();
        roleHelper = new RoleHelper();
        studentRepository = new StudentRepository();

        // Validate role - only students can access
        validateAccess();

        // Initialize Views
        presentCountText = findViewById(R.id.presentCountText);
        lateCountText = findViewById(R.id.lateCountText);
        absentCountText = findViewById(R.id.absentCountText);

        myProfileCard = findViewById(R.id.myProfileCard);
        myQRCard = findViewById(R.id.myQRCard);
        attendanceHistoryCard = findViewById(R.id.attendanceHistoryCard);

        toolbar = findViewById(R.id.toolbar);
        logoutButton = findViewById(R.id.logoutButton);

        // Set up toolbar
        if (toolbar != null) {
            toolbar.setTitle("Student Dashboard");
        }

        // Find the student record linked to the current user's email
        findStudentRecord();

        // Card Click Listeners
        myProfileCard.setOnClickListener(v -> {
            if (currentStudentId != null) {
                Intent intent = new Intent(StudentDashboardActivity.this, StudentProfileActivity.class);
                intent.putExtra("studentId", currentStudentId);
                startActivity(intent);
                overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            } else {
                Toast.makeText(this, "Student profile not found.", Toast.LENGTH_SHORT).show();
            }
        });

        myQRCard.setOnClickListener(v -> {
            if (currentStudentId != null) {
                loadStudentForQR();
            } else {
                Toast.makeText(this, "Student record not found.", Toast.LENGTH_SHORT).show();
            }
        });

        attendanceHistoryCard.setOnClickListener(v -> {
            if (currentStudentId != null) {
                Intent intent = new Intent(StudentDashboardActivity.this, StudentAttendanceHistoryActivity.class);
                intent.putExtra("studentId", currentStudentId);
                intent.putExtra("studentName", "");
                startActivity(intent);
                overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
            } else {
                Toast.makeText(this, "Student record not found.", Toast.LENGTH_SHORT).show();
            }
        });

        // Logout Button
        if (logoutButton != null) {
            logoutButton.setOnClickListener(v -> performLogout());
        }
    }

    /**
     * Validate that the current user has student role.
     */
    private void validateAccess() {
        if (firebaseAuth.getCurrentUser() == null) {
            RoleHelper.redirectToLogin(this);
            return;
        }

        roleHelper.getCurrentUserRole()
                .addOnSuccessListener(role -> {
                    if (role == null) {
                        Toast.makeText(this, "Account role not configured.", Toast.LENGTH_LONG).show();
                        RoleHelper.redirectToLogin(this);
                        finish();
                    } else if (!RoleHelper.ROLE_STUDENT.equals(role)) {
                        Toast.makeText(this, "Access denied. Student access required.", Toast.LENGTH_LONG).show();
                        RoleHelper.routeToDashboard(this, role, true);
                        finish();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Failed to verify access.", Toast.LENGTH_LONG).show();
                    RoleHelper.redirectToLogin(this);
                    finish();
                });
    }

    /**
     * Find the student record linked to the current user's email.
     */
    private void findStudentRecord() {
        String userEmail = roleHelper.getCurrentUserEmail();
        if (userEmail.isEmpty()) return;

        // Search students collection by email or parentEmail
        firebaseFirestore.collection("students")
                .whereEqualTo("status", "active")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String email = doc.getString("email");
                        String parentEmail = doc.getString("parentEmail");
                        if (userEmail.equalsIgnoreCase(email) || userEmail.equalsIgnoreCase(parentEmail)) {
                            currentStudentId = doc.getString("studentId");
                            if (currentStudentId == null || currentStudentId.isEmpty()) {
                                currentStudentId = doc.getId();
                            }
                            loadAttendanceStats();
                            return;
                        }
                    }
                    // If no match by email, try matching by userId as studentId
                    String uid = firebaseAuth.getCurrentUser() != null ? firebaseAuth.getCurrentUser().getUid() : "";
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String docId = doc.getId();
                        if (uid.equals(docId)) {
                            currentStudentId = doc.getString("studentId");
                            if (currentStudentId == null || currentStudentId.isEmpty()) {
                                currentStudentId = docId;
                            }
                            loadAttendanceStats();
                            return;
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    // Could not load students
                });
    }

    /**
     * Load personal attendance statistics.
     */
    private void loadAttendanceStats() {
        if (currentStudentId == null) return;

        studentRepository.getAttendanceStats(currentStudentId)
                .addOnSuccessListener(stats -> {
                    presentCountText.setText(String.valueOf(stats.getOrDefault("present", 0)));
                    lateCountText.setText(String.valueOf(stats.getOrDefault("late", 0)));
                    absentCountText.setText(String.valueOf(stats.getOrDefault("absent", 0)));
                })
                .addOnFailureListener(e -> {
                    presentCountText.setText("0");
                    lateCountText.setText("0");
                    absentCountText.setText("0");
                });
    }

    /**
     * Load student data and navigate to QR display.
     */
    private void loadStudentForQR() {
        studentRepository.getStudent(currentStudentId)
                .addOnSuccessListener(documentSnapshot -> {
                    com.qrattendance.system.models.Student student = documentSnapshot.toObject(com.qrattendance.system.models.Student.class);
                    if (student != null && student.getQrCodeValue() != null) {
                        Intent intent = new Intent(StudentDashboardActivity.this, StudentQRActivity.class);
                        intent.putExtra("studentId", student.getStudentId());
                        intent.putExtra("firstName", student.getFirstName() != null ? student.getFirstName() : "");
                        intent.putExtra("lastName", student.getLastName() != null ? student.getLastName() : "");
                        intent.putExtra("qrCodeValue", student.getQrCodeValue());
                        startActivity(intent);
                        overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    } else {
                        Toast.makeText(this, "QR code not available", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Failed to load QR: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    /**
     * Perform user logout.
     */
    private void performLogout() {
        firebaseAuth.signOut();
        Intent intent = new Intent(StudentDashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @SuppressWarnings("deprecation")
    private void overrideTransition(int enterAnim, int exitAnim) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, enterAnim, exitAnim);
        } else {
            overridePendingTransition(enterAnim, exitAnim);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (currentStudentId != null) {
            loadAttendanceStats();
        }
    }
}