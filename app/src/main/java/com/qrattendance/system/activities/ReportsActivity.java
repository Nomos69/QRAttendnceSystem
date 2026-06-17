package com.qrattendance.system.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.android.material.appbar.MaterialToolbar;
import com.qrattendance.system.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * ReportsActivity - Generate attendance reports and analytics
 * 
 * Features:
 * - Overall attendance statistics
 * - Student-wise attendance report
 * - Daily attendance trends
 * - Grade-wise attendance summary
 * - Export reports to PDF/Excel
 * - Date range selection for reports
 * 
 * Statistics to Display:
 * - Total students
 * - Average attendance percentage
 * - Highest attendance
 * - Lowest attendance
 * - Late students count
 * - Absent students count
 * 
 * TODO: Firestore Integration
 * 1. Query attendance records for date range
 * 2. Calculate statistics
 * 3. Generate grade-wise summaries
 * 4. Calculate trends
 * 
 * TODO: Data Visualization
 * 1. Add charts/graphs for attendance trends
 * 2. Show attendance percentage by grade
 * 3. Show daily attendance chart
 */
public class ReportsActivity extends AppCompatActivity {

    private EditText dateFromEditText;
    private EditText dateToEditText;
    private Button generateReportButton;
    private Button exportReportButton;

    private TextView totalStudentsText;
    private TextView averageAttendanceText;
    private TextView totalPresentText;
    private TextView totalAbsentText;
    private TextView totalLateText;
    private TextView attendancePercentageText;

    private FirebaseFirestore firebaseFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        // Initialize Firebase
        firebaseFirestore = FirebaseFirestore.getInstance();

        // Set up Toolbar with back navigation
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize Views
        dateFromEditText = findViewById(R.id.dateFromEditText);
        dateToEditText = findViewById(R.id.dateToEditText);
        generateReportButton = findViewById(R.id.generateReportButton);
        exportReportButton = findViewById(R.id.exportReportButton);

        totalStudentsText = findViewById(R.id.totalStudentsText);
        averageAttendanceText = findViewById(R.id.averageAttendanceText);
        totalPresentText = findViewById(R.id.totalPresentText);
        totalAbsentText = findViewById(R.id.totalAbsentText);
        totalLateText = findViewById(R.id.totalLateText);
        attendancePercentageText = findViewById(R.id.attendancePercentageText);

        // Set default date range (current month)
        setDefaultDateRange();

        // Button Click Listeners
        generateReportButton.setOnClickListener(v -> generateReport());
        exportReportButton.setOnClickListener(v -> exportReport());

        // Load initial report
        generateReport();
    }

    /**
     * Set default date range (first day to today of current month)
     */
    private void setDefaultDateRange() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = dateFormat.format(new Date());
        String firstDayOfMonth = today.substring(0, 7) + "-01";

        dateFromEditText.setText(firstDayOfMonth);
        dateToEditText.setText(today);
    }

    /**
     * Generate attendance report for selected date range
     */
    private void generateReport() {
        String dateFrom = dateFromEditText.getText().toString().trim();
        String dateTo = dateToEditText.getText().toString().trim();

        if (dateFrom.isEmpty() || dateTo.isEmpty()) {
            Toast.makeText(this, "Please select date range", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show loading state
        generateReportButton.setEnabled(false);
        generateReportButton.setText("Generating...");

        // 1. Get total students count
        firebaseFirestore.collection("students")
                .get()
                .addOnSuccessListener(studentSnapshots -> {
                    int totalStudents = studentSnapshots.size();
                    totalStudentsText.setText(String.valueOf(totalStudents));

                    // 2. Get attendance statistics for date range
                    firebaseFirestore.collection("attendance")
                            .whereGreaterThanOrEqualTo("date", dateFrom)
                            .whereLessThanOrEqualTo("date", dateTo)
                            .get()
                            .addOnSuccessListener(attendanceSnapshots -> {
                                int present = 0, absent = 0, late = 0;
                                for (QueryDocumentSnapshot doc : attendanceSnapshots) {
                                    String status = doc.getString("status");
                                    if ("present".equals(status)) present++;
                                    else if ("absent".equals(status)) absent++;
                                    else if ("late".equals(status)) late++;
                                }

                                totalPresentText.setText(String.valueOf(present));
                                totalAbsentText.setText(String.valueOf(absent));
                                totalLateText.setText(String.valueOf(late));

                                // Calculate percentages
                                int totalAttendance = present + absent + late;
                                if (totalAttendance > 0) {
                                    double presentPercentage = (present * 100.0) / totalAttendance;
                                    attendancePercentageText.setText(String.format("%.1f%%", presentPercentage));
                                    averageAttendanceText.setText(String.format("%.1f%%", presentPercentage));
                                } else {
                                    attendancePercentageText.setText("N/A");
                                    averageAttendanceText.setText("N/A");
                                }

                                generateReportButton.setEnabled(true);
                                generateReportButton.setText(R.string.generate);
                                Toast.makeText(ReportsActivity.this,
                                        "Report generated for: " + dateFrom + " to " + dateTo, Toast.LENGTH_SHORT).show();
                            })
                            .addOnFailureListener(e -> {
                                showError("Failed to load attendance data");
                                generateReportButton.setEnabled(true);
                                generateReportButton.setText(R.string.generate);
                            });
                })
                .addOnFailureListener(e -> {
                    showError("Failed to load student count");
                    generateReportButton.setEnabled(true);
                    generateReportButton.setText(R.string.generate);
                });
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        totalStudentsText.setText("0");
        totalPresentText.setText("0");
        totalAbsentText.setText("0");
        totalLateText.setText("0");
        attendancePercentageText.setText("0%");
        averageAttendanceText.setText("0%");
    }

    /**
     * Export report to PDF or Excel
     * TODO: Implement export functionality
     * 1. Format report data
     * 2. Generate PDF or Excel file
     * 3. Save to device storage
     * 4. Provide share option
     */
    private void exportReport() {
        // TODO: Implement export to PDF/Excel
        // 1. Create PDF document with report
        // 2. Include title, date range, and statistics
        // 3. Add tables for student-wise details
        // 4. Save to Downloads folder
        // 5. Show success message

        Toast.makeText(this, "Export feature coming soon", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        generateReport();
    }
}
