package com.qrattendance.system.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.qrattendance.system.R;
import com.qrattendance.system.models.Student;
import com.qrattendance.system.repositories.StudentRepository;

/**
 * StudentRegistrationActivity - Register a new student with QR code generation.
 *
 * Features:
 * - Student information input (ID, Name, Grade, Section, Address)
 * - Parent/Guardian information input
 * - Validation for required fields, duplicate IDs, and QR values
 * - Automatic QR code generation upon registration
 * - Navigation to QR display screen after successful registration
 */
public class StudentRegistrationActivity extends AppCompatActivity {

    private TextInputEditText studentIdInput;
    private TextInputEditText firstNameInput;
    private TextInputEditText lastNameInput;
    private TextInputEditText gradeLevelInput;
    private TextInputEditText sectionInput;
    private TextInputEditText addressInput;
    private TextInputEditText parentNameInput;
    private TextInputEditText parentContactInput;
    private TextInputEditText parentEmailInput;
    private MaterialButton registerButton;

    private StudentRepository studentRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_registration);

        // Initialize Repository
        studentRepository = new StudentRepository();

        // Initialize Views
        studentIdInput = findViewById(R.id.studentIdInput);
        firstNameInput = findViewById(R.id.firstNameInput);
        lastNameInput = findViewById(R.id.lastNameInput);
        gradeLevelInput = findViewById(R.id.gradeLevelInput);
        sectionInput = findViewById(R.id.sectionInput);
        addressInput = findViewById(R.id.addressInput);
        parentNameInput = findViewById(R.id.parentNameInput);
        parentContactInput = findViewById(R.id.parentContactInput);
        parentEmailInput = findViewById(R.id.parentEmailInput);
        registerButton = findViewById(R.id.registerButton);

        // Set Title
        setTitle("Student Registration");

        // Register Button Click
        registerButton.setOnClickListener(v -> registerStudent());
    }

    /**
     * Validate inputs and register the student.
     */
    private void registerStudent() {
        String studentId = studentIdInput.getText().toString().trim();
        String firstName = firstNameInput.getText().toString().trim();
        String lastName = lastNameInput.getText().toString().trim();
        String gradeLevel = gradeLevelInput.getText().toString().trim();
        String section = sectionInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        String parentName = parentNameInput.getText().toString().trim();
        String parentContact = parentContactInput.getText().toString().trim();
        String parentEmail = parentEmailInput.getText().toString().trim();

        // Validate required fields
        String validationError = studentRepository.validateStudentInput(studentId, firstName, lastName, gradeLevel, section);
        if (validationError != null) {
            Toast.makeText(this, validationError, Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate optional fields
        String contactError = studentRepository.validateParentContact(parentContact);
        if (contactError != null) {
            Toast.makeText(this, contactError, Toast.LENGTH_SHORT).show();
            return;
        }

        String emailError = studentRepository.validateParentEmail(parentEmail);
        if (emailError != null) {
            Toast.makeText(this, emailError, Toast.LENGTH_SHORT).show();
            return;
        }

        // Check for duplicate Student ID
        registerButton.setEnabled(false);
        registerButton.setText("Checking...");

        studentRepository.isStudentIdDuplicate(studentId)
                .addOnSuccessListener(isDuplicate -> {
                    if (isDuplicate) {
                        Toast.makeText(StudentRegistrationActivity.this,
                                "Student ID already exists: " + studentId, Toast.LENGTH_LONG).show();
                        registerButton.setEnabled(true);
                        registerButton.setText("Register Student");
                        return;
                    }

                    // Generate unique QR code value
                    final String[] qrCodeValue = {studentRepository.generateQRCodeValue(studentId)};

                    // Check for duplicate QR value
                    studentRepository.isQRCodeDuplicate(qrCodeValue[0])
                            .addOnSuccessListener(isQRDuplicate -> {
                                final String finalQRValue;
                                if (isQRDuplicate) {
                                    // Append timestamp to make it unique
                                    finalQRValue = qrCodeValue[0] + "_" + System.currentTimeMillis();
                                } else {
                                    finalQRValue = qrCodeValue[0];
                                }

                                // Create Student object
                                Student student = new Student(
                                        studentId, firstName, lastName, gradeLevel, section,
                                        parentName, parentContact, parentEmail, address, finalQRValue
                                );

                                // Save to Firestore
                                registerButton.setText("Saving...");
                                studentRepository.addStudent(student)
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(StudentRegistrationActivity.this,
                                                    "Student registered successfully!", Toast.LENGTH_SHORT).show();

                                            // Navigate to QR display
                                            Intent intent = new Intent(StudentRegistrationActivity.this, StudentQRActivity.class);
                                            intent.putExtra("studentId", studentId);
                                            intent.putExtra("firstName", firstName);
                                            intent.putExtra("lastName", lastName);
                                            intent.putExtra("qrCodeValue", finalQRValue);
                                            startActivity(intent);

                                            // Clear form
                                            clearFields();
                                            registerButton.setEnabled(true);
                                            registerButton.setText("Register Student");
                                        })
                                        .addOnFailureListener(e -> {
                                            Toast.makeText(StudentRegistrationActivity.this,
                                                    "Failed to register: " + getErrorMessage(e), Toast.LENGTH_LONG).show();
                                            registerButton.setEnabled(true);
                                            registerButton.setText("Register Student");
                                        });
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(StudentRegistrationActivity.this,
                                        "Error checking QR: " + getErrorMessage(e), Toast.LENGTH_LONG).show();
                                registerButton.setEnabled(true);
                                registerButton.setText("Register Student");
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(StudentRegistrationActivity.this,
                            "Error checking ID: " + getErrorMessage(e), Toast.LENGTH_LONG).show();
                    registerButton.setEnabled(true);
                    registerButton.setText("Register Student");
                });
    }

    /**
     * Clear all input fields.
     */
    private void clearFields() {
        studentIdInput.setText("");
        firstNameInput.setText("");
        lastNameInput.setText("");
        gradeLevelInput.setText("");
        sectionInput.setText("");
        addressInput.setText("");
        parentNameInput.setText("");
        parentContactInput.setText("");
        parentEmailInput.setText("");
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