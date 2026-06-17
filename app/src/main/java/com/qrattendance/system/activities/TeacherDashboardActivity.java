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
import com.qrattendance.system.utils.RoleHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * TeacherDashboardActivity - Dashboard for teachers.
 *
 * Features:
 * - View attendance statistics (students, present, absent, late)
 * - Scan QR codes for attendance
 * - View students list
 * - View attendance history
 * - View reports
 *
 * Teachers cannot:
 * - Change roles
 * - Create admins
 * - Delete admins
 * - Access admin-only screens
 */
public class TeacherDashboardActivity extends AppCompatActivity {

    private TextView totalStudentsText;
    private TextView presentTodayText;
    private TextView absentTodayText;
    private TextView lateTodayText;

    private MaterialCardView qrScanCard;
    private MaterialCardView viewStudentsCard;
    private MaterialCardView attendanceHistoryCard;
    private MaterialCardView reportsCard;

    private MaterialToolbar toolbar;
    private TextView logoutButton;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseFirestore;
    private RoleHelper roleHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_dashboard);

        // Initialize Firebase
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();
        roleHelper = new RoleHelper();

        // Validate role - only teachers and admins can access
        validateAccess();

        // Initialize Views
        totalStudentsText = findViewById(R.id.totalStudentsText);
        presentTodayText = findViewById(R.id.presentTodayText);
        absentTodayText = findViewById(R.id.absentTodayText);
        lateTodayText = findViewById(R.id.lateTodayText);

        qrScanCard = findViewById(R.id.qrScanCard);
        viewStudentsCard = findViewById(R.id.viewStudentsCard);
        attendanceHistoryCard = findViewById(R.id.attendanceHistoryCard);
        reportsCard = findViewById(R.id.reportsCard);

        toolbar = findViewById(R.id.toolbar);
        logoutButton = findViewById(R.id.logoutButton);

        // Set up toolbar
        if (toolbar != null) {
            toolbar.setTitle("Teacher Dashboard");
        }

        // Load dashboard data
        loadDashboardData();

        // Card Click Listeners
        qrScanCard.setOnClickListener(v -> {
            startActivity(new Intent(TeacherDashboardActivity.this, QRScannerActivity.class));
            overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        viewStudentsCard.setOnClickListener(v -> {
            startActivity(new Intent(TeacherDashboardActivity.this, StudentManagementActivity.class));
            overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        attendanceHistoryCard.setOnClickListener(v -> {
            startActivity(new Intent(TeacherDashboardActivity.this, AttendanceHistoryActivity.class));
            overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        reportsCard.setOnClickListener(v -> {
            startActivity(new Intent(TeacherDashboardActivity.this, ReportsActivity.class));
            overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Logout Button
        if (logoutButton != null) {
            logoutButton.setOnClickListener(v -> performLogout());
        }
    }

    /**
     * Validate that the current user has teacher or admin role.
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
                    } else if (!RoleHelper.ROLE_TEACHER.equals(role) && !RoleHelper.ROLE_ADMIN.equals(role)) {
                        Toast.makeText(this, "Access denied. Teacher access required.", Toast.LENGTH_LONG).show();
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
     * Load dashboard data from Firestore.
     */
    private void loadDashboardData() {
        firebaseFirestore.collection("students")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots ->
                        totalStudentsText.setText(String.valueOf(queryDocumentSnapshots.size())))
                .addOnFailureListener(e -> totalStudentsText.setText("0"));

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        firebaseFirestore.collection("attendance")
                .whereEqualTo("date", today)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int present = 0;
                    int absent = 0;
                    int late = 0;

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String status = doc.getString("status");
                        if ("present".equalsIgnoreCase(status)) {
                            present++;
                        } else if ("absent".equalsIgnoreCase(status)) {
                            absent++;
                        } else if ("late".equalsIgnoreCase(status)) {
                            late++;
                        }
                    }

                    presentTodayText.setText(String.valueOf(present));
                    absentTodayText.setText(String.valueOf(absent));
                    lateTodayText.setText(String.valueOf(late));
                })
                .addOnFailureListener(e -> {
                    presentTodayText.setText("0");
                    absentTodayText.setText("0");
                    lateTodayText.setText("0");
                });
    }

    /**
     * Perform user logout.
     */
    private void performLogout() {
        firebaseAuth.signOut();
        Intent intent = new Intent(TeacherDashboardActivity.this, LoginActivity.class);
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
        loadDashboardData();
    }
}