package com.qrattendance.system.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.qrattendance.system.R;
import com.qrattendance.system.adapters.AttendanceHistoryAdapter;
import com.qrattendance.system.models.AttendanceRecord;
import com.qrattendance.system.repositories.StudentRepository;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * StudentAttendanceHistoryActivity - View attendance history for a specific student.
 *
 * Features:
 * - Display attendance records in a RecyclerView
 * - Filter by month and year
 * - Search by date
 * - No records message when empty
 */
public class StudentAttendanceHistoryActivity extends AppCompatActivity {

    private TextView studentInfoHeader;
    private TextInputEditText monthFilterInput;
    private TextInputEditText yearFilterInput;
    private TextInputEditText searchInput;
    private MaterialButton filterButton;
    private RecyclerView attendanceRecyclerView;
    private View noRecordsLayout;

    private List<AttendanceRecord> attendanceList;
    private AttendanceHistoryAdapter attendanceAdapter;
    private StudentRepository studentRepository;

    private String studentId;
    private String studentName;
    private List<AttendanceRecord> allRecords; // Full unfiltered list

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_attendance_history);

        // Initialize Repository
        studentRepository = new StudentRepository();

        // Initialize Views
        studentInfoHeader = findViewById(R.id.studentInfoHeader);
        monthFilterInput = findViewById(R.id.monthFilterInput);
        yearFilterInput = findViewById(R.id.yearFilterInput);
        searchInput = findViewById(R.id.searchInput);
        filterButton = findViewById(R.id.filterButton);
        attendanceRecyclerView = findViewById(R.id.attendanceRecyclerView);
        noRecordsLayout = findViewById(R.id.noRecordsLayout);

        setTitle("Attendance History");

        // Get student ID from intent
        studentId = getIntent().getStringExtra("studentId");
        studentName = getIntent().getStringExtra("studentName");

        if (studentId == null || studentId.isEmpty()) {
            Toast.makeText(this, "No student specified", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Set student info header
        if (studentName != null && !studentName.isEmpty()) {
            studentInfoHeader.setText("Student: " + studentName + " (" + studentId + ")");
        } else {
            studentInfoHeader.setText("Student ID: " + studentId);
        }

        // Setup RecyclerView
        attendanceList = new ArrayList<>();
        allRecords = new ArrayList<>();
        attendanceAdapter = new AttendanceHistoryAdapter(attendanceList);
        attendanceRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        attendanceRecyclerView.setAdapter(attendanceAdapter);

        // Load attendance records
        loadAttendanceHistory();

        // Set default filter values to current month/year
        Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
        int currentMonth = calendar.get(Calendar.MONTH) + 1; // Calendar.MONTH is 0-based
        int currentYear = calendar.get(Calendar.YEAR);
        monthFilterInput.setText(String.valueOf(currentMonth));
        yearFilterInput.setText(String.valueOf(currentYear));

        // Filter button
        filterButton.setOnClickListener(v -> applyFilters());

        // Search on text change
        searchInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applySearchFilter(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }

    /**
     * Load attendance history from Firestore.
     */
    private void loadAttendanceHistory() {
        studentRepository.getAttendanceHistory(studentId)
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allRecords.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        AttendanceRecord record = document.toObject(AttendanceRecord.class);
                        if (record.getAttendanceId() == null || record.getAttendanceId().isEmpty()) {
                            record.setAttendanceId(document.getId());
                        }
                        allRecords.add(record);
                    }

                    // Apply default filter (current month)
                    applyFilters();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(StudentAttendanceHistoryActivity.this,
                            "Failed to load records: " + getErrorMessage(e), Toast.LENGTH_SHORT).show();
                    updateEmptyState();
                });
    }

    /**
     * Apply month/year filter to the attendance records.
     */
    private void applyFilters() {
        String monthStr = monthFilterInput.getText().toString().trim();
        String yearStr = yearFilterInput.getText().toString().trim();

        List<AttendanceRecord> filteredList = new ArrayList<>();

        for (AttendanceRecord record : allRecords) {
            String dateStr = record.getDate();
            if (dateStr == null || dateStr.isEmpty()) continue;

            boolean matchesFilter = true;

            // Filter by month
            if (!TextUtils.isEmpty(monthStr)) {
                try {
                    int filterMonth = Integer.parseInt(monthStr);
                    String[] dateParts = dateStr.split("-");
                    if (dateParts.length >= 2) {
                        int recordMonth = Integer.parseInt(dateParts[1]);
                        if (recordMonth != filterMonth) {
                            matchesFilter = false;
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            // Filter by year
            if (matchesFilter && !TextUtils.isEmpty(yearStr)) {
                try {
                    int filterYear = Integer.parseInt(yearStr);
                    String[] dateParts = dateStr.split("-");
                    if (dateParts.length >= 1) {
                        int recordYear = Integer.parseInt(dateParts[0]);
                        if (recordYear != filterYear) {
                            matchesFilter = false;
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            if (matchesFilter) {
                filteredList.add(record);
            }
        }

        attendanceList.clear();
        attendanceList.addAll(filteredList);
        attendanceAdapter.notifyDataSetChanged();
        updateEmptyState();
    }

    /**
     * Apply search filter by date string (searches from allRecords, stacked on top of month/year filter).
     */
    private void applySearchFilter(String query) {
        if (TextUtils.isEmpty(query)) {
            // Re-apply month/year filter
            applyFilters();
            return;
        }

        // First apply month/year filter to all records
        String monthStr = monthFilterInput.getText().toString().trim();
        String yearStr = yearFilterInput.getText().toString().trim();
        String normalizedQuery = query.toLowerCase();

        List<AttendanceRecord> filteredList = new ArrayList<>();

        for (AttendanceRecord record : allRecords) {
            // Apply month/year filter first
            String dateStr = record.getDate();
            if (dateStr == null || dateStr.isEmpty()) continue;

            boolean matchesFilter = true;

            // Filter by month
            if (!TextUtils.isEmpty(monthStr)) {
                try {
                    int filterMonth = Integer.parseInt(monthStr);
                    String[] dateParts = dateStr.split("-");
                    if (dateParts.length >= 2) {
                        int recordMonth = Integer.parseInt(dateParts[1]);
                        if (recordMonth != filterMonth) {
                            matchesFilter = false;
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            // Filter by year
            if (matchesFilter && !TextUtils.isEmpty(yearStr)) {
                try {
                    int filterYear = Integer.parseInt(yearStr);
                    String[] dateParts = dateStr.split("-");
                    if (dateParts.length >= 1) {
                        int recordYear = Integer.parseInt(dateParts[0]);
                        if (recordYear != filterYear) {
                            matchesFilter = false;
                        }
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            // Apply search filter
            if (matchesFilter) {
                String lowerDateStr = dateStr.toLowerCase();
                if (lowerDateStr.contains(normalizedQuery)) {
                    filteredList.add(record);
                }
            }
        }

        // Update the displayed list
        attendanceList.clear();
        attendanceList.addAll(filteredList);
        attendanceAdapter.notifyDataSetChanged();
        updateEmptyState();
    }

    /**
     * Show/hide empty state message.
     */
    private void updateEmptyState() {
        if (attendanceList.isEmpty()) {
            noRecordsLayout.setVisibility(View.VISIBLE);
            attendanceRecyclerView.setVisibility(View.GONE);
        } else {
            noRecordsLayout.setVisibility(View.GONE);
            attendanceRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    /**
     * Get a user-friendly error message.
     */
    private String getErrorMessage(Exception exception) {
        return exception == null || exception.getMessage() == null
                ? "Please try again"
                : exception.getMessage();
    }
}