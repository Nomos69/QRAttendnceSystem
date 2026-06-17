package com.qrattendance.system.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.android.material.appbar.MaterialToolbar;
import com.qrattendance.system.R;
import com.qrattendance.system.adapters.StudentAdapter;
import com.qrattendance.system.models.Student;
import com.qrattendance.system.repositories.StudentRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * StudentManagementActivity - Manage student records
 * 
 * Features:
 * - View list of all students
 * - Navigate to student registration
 * - View student profile on click
 * - Edit/Delete student records
 * - Generate QR codes for students
 */
public class StudentManagementActivity extends AppCompatActivity {

    private Button addStudentButton;
    private Button generateQRButton;

    private RecyclerView studentsRecyclerView;
    private List<Student> studentList;
    private StudentAdapter studentAdapter;

    private StudentRepository studentRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_management);

        // Initialize Repository
        studentRepository = new StudentRepository();

        // Set up Toolbar with back navigation
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize Views
        addStudentButton = findViewById(R.id.addStudentButton);
        generateQRButton = findViewById(R.id.generateQRButton);
        studentsRecyclerView = findViewById(R.id.studentsRecyclerView);

        // Setup RecyclerView with the new StudentAdapter
        studentList = new ArrayList<>();
        studentAdapter = new StudentAdapter(studentList);
        studentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        studentsRecyclerView.setAdapter(studentAdapter);

        // Set click listeners on adapter
        studentAdapter.setOnStudentClickListener(new StudentAdapter.OnStudentClickListener() {
            @Override
            public void onStudentClick(Student student) {
                // Navigate to student profile
                Intent intent = new Intent(StudentManagementActivity.this, StudentProfileActivity.class);
                intent.putExtra("studentId", student.getStudentId());
                startActivity(intent);
            }

            @Override
            public void onStudentLongClick(Student student) {
                // Show delete option
                showDeleteDialog(student);
            }

            @Override
            public void onStudentQrClick(Student student) {
                // Navigate directly to QR display
                Intent intent = new Intent(StudentManagementActivity.this, StudentQRActivity.class);
                intent.putExtra("studentId", student.getStudentId());
                intent.putExtra("firstName", student.getFirstName() != null ? student.getFirstName() : "");
                intent.putExtra("lastName", student.getLastName() != null ? student.getLastName() : "");
                intent.putExtra("qrCodeValue", student.getQrCodeValue() != null ? student.getQrCodeValue() : "");
                intent.putExtra("isAdminView", true);
                startActivity(intent);
            }
        });

        // Load students from Firestore
        loadStudents();

        // Button Click Listeners
        addStudentButton.setOnClickListener(v -> {
            // Navigate to the new StudentRegistrationActivity
            startActivity(new Intent(StudentManagementActivity.this, StudentRegistrationActivity.class));
        });

        generateQRButton.setOnClickListener(v -> generateQRForStudent());
    }

    /**
     * Show dialog to confirm student deletion.
     */
    private void showDeleteDialog(Student student) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to deactivate " + student.getFullName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    studentRepository.deleteStudent(student.getStudentId())
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(StudentManagementActivity.this,
                                        "Student deactivated", Toast.LENGTH_SHORT).show();
                                loadStudents();
                            })
                            .addOnFailureListener(e ->
                                    Toast.makeText(StudentManagementActivity.this,
                                            "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Generate QR code for a student by navigating to QR activity.
     */
    private void generateQRForStudent() {
        if (studentList.isEmpty()) {
            Toast.makeText(this, "No students available", Toast.LENGTH_SHORT).show();
            return;
        }

        // Show dialog to select a student for QR generation
        String[] studentNames = new String[studentList.size()];
        for (int i = 0; i < studentList.size(); i++) {
            studentNames[i] = studentList.get(i).getFullName() + " (" + studentList.get(i).getStudentId() + ")";
        }

        new AlertDialog.Builder(this)
                .setTitle("Select Student for QR")
                .setItems(studentNames, (dialog, which) -> {
                    Student selected = studentList.get(which);
                    Intent intent = new Intent(StudentManagementActivity.this, StudentQRActivity.class);
                    intent.putExtra("studentId", selected.getStudentId());
                    intent.putExtra("firstName", selected.getFirstName() != null ? selected.getFirstName() : "");
                    intent.putExtra("lastName", selected.getLastName() != null ? selected.getLastName() : "");
                    intent.putExtra("qrCodeValue", selected.getQrCodeValue() != null ? selected.getQrCodeValue() : "");
                    intent.putExtra("isAdminView", true);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    /**
     * Load students from Firestore using the repository.
     */
    private void loadStudents() {
        studentRepository.getAllStudents()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    studentList.clear();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Student student = document.toObject(Student.class);
                        if (student.getStudentId() == null || student.getStudentId().isEmpty()) {
                            student.setStudentId(document.getId());
                        }
                        studentList.add(student);
                    }
                    studentAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(StudentManagementActivity.this,
                                "Could not load students: " + getErrorMessage(e), Toast.LENGTH_SHORT).show());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    private String getErrorMessage(Exception exception) {
        return exception == null || exception.getMessage() == null
                ? "Please try again"
                : exception.getMessage();
    }
}