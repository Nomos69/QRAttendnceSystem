package com.qrattendance.system.activities;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.coordinatorlayout.widget.CoordinatorLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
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
 * DashboardActivity - Redesigned modern dashboard with Material Design 3
 *
 * Features:
 * - MaterialToolbar with logout action
 * - Bottom Navigation Bar with 5 tabs
 * - Modern statistic cards with icons
 * - Quick action cards with vector icons
 * - Full light/dark theme support
 */
public class DashboardActivity extends AppCompatActivity {

    private TextView totalStudentsText;
    private TextView presentTodayText;
    private TextView absentTodayText;
    private TextView lateTodayText;

    private MaterialCardView qrScanCard;
    private MaterialCardView studentManagementCard;
    private MaterialCardView attendanceHistoryCard;
    private MaterialCardView reportsCard;

    private MaterialToolbar toolbar;
    private TextView logoutButton;
    private BottomNavigationView bottomNavigation;

    private FirebaseAuth firebaseAuth;
    private FirebaseFirestore firebaseFirestore;
    private RoleHelper roleHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize Firebase Auth
        firebaseAuth = FirebaseAuth.getInstance();
        firebaseFirestore = FirebaseFirestore.getInstance();
        roleHelper = new RoleHelper();

        // Validate role - only admins can access this dashboard
        validateAccess();

        // Initialize Views
        totalStudentsText = findViewById(R.id.totalStudentsText);
        presentTodayText = findViewById(R.id.presentTodayText);
        absentTodayText = findViewById(R.id.absentTodayText);
        lateTodayText = findViewById(R.id.lateTodayText);

        qrScanCard = findViewById(R.id.qrScanCard);
        studentManagementCard = findViewById(R.id.studentManagementCard);
        attendanceHistoryCard = findViewById(R.id.attendanceHistoryCard);
        reportsCard = findViewById(R.id.reportsCard);

        toolbar = findViewById(R.id.toolbar);
        logoutButton = findViewById(R.id.logoutButton);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        setDashboardCounts(0, 0, 0, 0);
        loadDashboardData();

        // Set up toolbar
        if (toolbar != null) {
            toolbar.setTitle(R.string.app_name);
        }

        // Set up bottom navigation
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.navigation_dashboard);
            bottomNavigation.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_dashboard) {
                    return true;
                } else if (itemId == R.id.navigation_students) {
                    startActivity(new Intent(DashboardActivity.this, StudentManagementActivity.class));
                    overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    return true;
                } else if (itemId == R.id.navigation_scan) {
                    startActivity(new Intent(DashboardActivity.this, QRScannerActivity.class));
                    overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    return true;
                } else if (itemId == R.id.navigation_reports) {
                    startActivity(new Intent(DashboardActivity.this, ReportsActivity.class));
                    overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    return true;
                } else if (itemId == R.id.navigation_profile) {
                    // Profile screen - for now navigate to a generic profile
                    // Could also show a dialog or navigate to a ProfileActivity
                    return true;
                }
                return false;
            });
        }

        // Card Click Listeners with transitions
        qrScanCard.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, QRScannerActivity.class));
            overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        studentManagementCard.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, StudentManagementActivity.class));
            overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        attendanceHistoryCard.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, AttendanceHistoryActivity.class));
            overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        reportsCard.setOnClickListener(v -> {
            startActivity(new Intent(DashboardActivity.this, ReportsActivity.class));
            overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        });

        // Logout Button Click Listener
        if (logoutButton != null) {
            logoutButton.setOnClickListener(v -> performLogout());
        }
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
                .addOnFailureListener(e -> setDashboardCounts(
                        parseCount(totalStudentsText.getText().toString()), 0, 0, 0));
    }

    private void setDashboardCounts(int total, int present, int absent, int late) {
        totalStudentsText.setText(String.valueOf(total));
        presentTodayText.setText(String.valueOf(present));
        absentTodayText.setText(String.valueOf(absent));
        lateTodayText.setText(String.valueOf(late));
    }

    private int parseCount(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Validate that the current user has admin role.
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
                    } else if (!RoleHelper.ROLE_ADMIN.equals(role)) {
                        Toast.makeText(this, "Access denied. Admin access required.", Toast.LENGTH_LONG).show();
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
     * Perform user logout
     */
    private void performLogout() {
        firebaseAuth.signOut();
        Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        overrideTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    /**
     * Transition override helper that uses the modern API on SDK 34+
     * and falls back to the deprecated method on older versions.
     */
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
        // Refresh dashboard data when returning to this activity
        loadDashboardData();
        // Ensure bottom nav stays on dashboard
        if (bottomNavigation != null) {
            bottomNavigation.setSelectedItemId(R.id.navigation_dashboard);
        }
    }
}