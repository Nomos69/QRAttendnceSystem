package com.qrattendance.system.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.android.material.appbar.MaterialToolbar;
import com.qrattendance.system.R;
import com.qrattendance.system.models.Attendance;

import java.util.ArrayList;
import java.util.List;

/**
 * AttendanceHistoryActivity - View attendance history records
 * 
 * Features:
 * - View all attendance records
 * - Filter by student
 * - Filter by date range
 * - Filter by status (Present/Late/Absent)
 * - Export attendance data
 * - Search functionality
 * 
 * TODO: RecyclerView Adapter
 * 1. Create AttendanceAdapter class
 * 2. Display attendance details in list items
 * 3. Show student name, date, time, and status
 * 
 * TODO: Firestore Integration
 * 1. Query attendance records with filters
 * 2. Implement date range filtering
 * 3. Implement status filtering
 * 4. Implement search by student name/ID
 */
public class AttendanceHistoryActivity extends AppCompatActivity {

    private EditText studentSearchEditText;
    private EditText dateFromEditText;
    private EditText dateToEditText;
    private Spinner statusSpinner;
    private Button filterButton;
    private Button exportButton;

    private RecyclerView attendanceRecyclerView;
    private List<Attendance> attendanceList;
    private AttendanceAdapter attendanceAdapter;

    private FirebaseFirestore firebaseFirestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_attendance_history);

        // Initialize Firebase
        firebaseFirestore = FirebaseFirestore.getInstance();

        // Set up Toolbar with back navigation
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize Views
        studentSearchEditText = findViewById(R.id.studentSearchEditText);
        dateFromEditText = findViewById(R.id.dateFromEditText);
        dateToEditText = findViewById(R.id.dateToEditText);
        statusSpinner = findViewById(R.id.statusSpinner);
        filterButton = findViewById(R.id.filterButton);
        exportButton = findViewById(R.id.exportButton);
        attendanceRecyclerView = findViewById(R.id.attendanceRecyclerView);

        // Setup RecyclerView
        attendanceList = new ArrayList<>();
        attendanceAdapter = new AttendanceAdapter(attendanceList);
        attendanceRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        attendanceRecyclerView.setAdapter(attendanceAdapter);

        // Load all attendance records
        loadAttendanceHistory();

        // Button Click Listeners
        filterButton.setOnClickListener(v -> applyFilters());
        exportButton.setOnClickListener(v -> exportAttendanceData());
    }

    /**
     * Load attendance history from Firestore.
     */
    private void loadAttendanceHistory() {
        firebaseFirestore.collection("attendance")
                .orderBy("scannedAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    attendanceList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Attendance attendance = document.toObject(Attendance.class);
                        if (attendance.getAttendanceId() == null || attendance.getAttendanceId().isEmpty()) {
                            attendance.setAttendanceId(document.getId());
                        }
                        attendanceList.add(attendance);
                    }
                    attendanceAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(AttendanceHistoryActivity.this,
                                "Could not load records: " + getErrorMessage(e), Toast.LENGTH_SHORT).show());
    }

    /**
     * Apply filters to attendance records.
     */
    private void applyFilters() {
        String studentSearch = studentSearchEditText.getText().toString().trim();
        String dateFrom = dateFromEditText.getText().toString().trim();
        String dateTo = dateToEditText.getText().toString().trim();
        String status = statusSpinner.getSelectedItem().toString();

        Query query = firebaseFirestore.collection("attendance");
        if (!TextUtils.isEmpty(dateFrom)) {
            query = query.whereGreaterThanOrEqualTo("date", dateFrom);
        }
        if (!TextUtils.isEmpty(dateTo)) {
            query = query.whereLessThanOrEqualTo("date", dateTo);
        }
        if (!"All".equalsIgnoreCase(status)) {
            query = query.whereEqualTo("status", status.toLowerCase());
        }

        query.get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    attendanceList.clear();
                    String normalizedSearch = studentSearch.toLowerCase();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Attendance attendance = document.toObject(Attendance.class);
                        if (attendance.getAttendanceId() == null || attendance.getAttendanceId().isEmpty()) {
                            attendance.setAttendanceId(document.getId());
                        }
                        if (matchesStudentSearch(attendance, normalizedSearch)) {
                            attendanceList.add(attendance);
                        }
                    }
                    attendanceAdapter.notifyDataSetChanged();
                    Toast.makeText(this, "Filters applied", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(AttendanceHistoryActivity.this,
                                "Could not apply filters: " + getErrorMessage(e), Toast.LENGTH_SHORT).show());
    }

    /**
     * Export attendance data to CSV or PDF
     * TODO: Implement export functionality
     * 1. Convert attendance list to CSV format
     * 2. Save to device storage
     * 3. Or provide option to share
     */
    private void exportAttendanceData() {
        // TODO: Implement export to CSV/PDF
        // 1. Create CSV file with attendance records
        // 2. Save to Downloads folder
        // 3. Show file saved message with path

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
        loadAttendanceHistory();
    }

    private boolean matchesStudentSearch(Attendance attendance, String normalizedSearch) {
        if (TextUtils.isEmpty(normalizedSearch)) {
            return true;
        }

        String studentId = attendance.getStudentId() == null ? "" : attendance.getStudentId().toLowerCase();
        String studentName = attendance.getStudentName() == null ? "" : attendance.getStudentName().toLowerCase();
        return studentId.contains(normalizedSearch) || studentName.contains(normalizedSearch);
    }

    private String getErrorMessage(Exception exception) {
        return exception == null || exception.getMessage() == null
                ? "Please try again"
                : exception.getMessage();
    }

    private static class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {
        private final List<Attendance> records;

        AttendanceAdapter(List<Attendance> records) {
            this.records = records;
        }

        @NonNull
        @Override
        public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            TextView textView = new TextView(parent.getContext());
            int padding = (int) (16 * parent.getResources().getDisplayMetrics().density);
            textView.setPadding(padding, padding, padding, padding);
            textView.setLayoutParams(new RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            return new AttendanceViewHolder(textView);
        }

        @Override
        public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
            Attendance attendance = records.get(position);
            holder.textView.setText(safe(attendance.getStudentName()) + " (" + safe(attendance.getStudentId()) + ")"
                    + "\n" + safe(attendance.getDate()) + " - " + safe(attendance.getStatus()));
        }

        @Override
        public int getItemCount() {
            return records.size();
        }

        private static String safe(String value) {
            return value == null || value.trim().isEmpty() ? "N/A" : value;
        }

        private static class AttendanceViewHolder extends RecyclerView.ViewHolder {
            private final TextView textView;

            AttendanceViewHolder(@NonNull TextView itemView) {
                super(itemView);
                textView = itemView;
            }
        }
    }
}
