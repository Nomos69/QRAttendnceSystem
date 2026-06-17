package com.qrattendance.system.activities;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.appbar.MaterialToolbar;
import com.qrattendance.system.R;
import com.qrattendance.system.repositories.StudentRepository;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/**
 * StudentQRActivity - Display generated QR code for a student.
 *
 * Features:
 * - Display student name and ID
 * - Generate and display QR code using ZXing
 * - Download QR code to device storage
 * - Share QR code via other apps
 * - Option to regenerate QR code (admin)
 */
public class StudentQRActivity extends AppCompatActivity {

    private TextView studentNameDisplay;
    private TextView studentIdDisplay;
    private ImageView qrCodeImageView;
    private TextView qrValueText;
    private MaterialButton downloadQRButton;
    private MaterialButton shareQRButton;
    private MaterialButton regenerateQRButton;

    private StudentRepository studentRepository;

    private String studentId;
    private String firstName;
    private String lastName;
    private String qrCodeValue;
    private Bitmap qrCodeBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_qr);

        // Initialize Repository
        studentRepository = new StudentRepository();

        // Set up Toolbar with back navigation
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Initialize Views
        studentNameDisplay = findViewById(R.id.studentNameDisplay);
        studentIdDisplay = findViewById(R.id.studentIdDisplay);
        qrCodeImageView = findViewById(R.id.qrCodeImageView);
        qrValueText = findViewById(R.id.qrValueText);
        downloadQRButton = findViewById(R.id.downloadQRButton);
        shareQRButton = findViewById(R.id.shareQRButton);
        regenerateQRButton = findViewById(R.id.regenerateQRButton);

        // Set Title
        setTitle("Student QR Code");

        // Get data from intent
        studentId = getIntent().getStringExtra("studentId");
        firstName = getIntent().getStringExtra("firstName");
        lastName = getIntent().getStringExtra("lastName");
        qrCodeValue = getIntent().getStringExtra("qrCodeValue");

        // Display student information
        String fullName = firstName + " " + lastName;
        studentNameDisplay.setText(fullName);
        studentIdDisplay.setText("ID: " + studentId);
        qrValueText.setText("QR: " + qrCodeValue);

        // Generate and display QR code
        generateAndDisplayQR();

        // Show regenerate button if coming from admin (not from registration)
        boolean isAdminView = getIntent().getBooleanExtra("isAdminView", false);
        if (isAdminView) {
            regenerateQRButton.setVisibility(android.view.View.VISIBLE);
        }

        // Button Click Listeners
        downloadQRButton.setOnClickListener(v -> downloadQRCode());
        shareQRButton.setOnClickListener(v -> shareQRCode());
        regenerateQRButton.setOnClickListener(v -> regenerateQRCode());
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    /**
     * Generate QR code bitmap and display it in the ImageView.
     */
    private void generateAndDisplayQR() {
        qrCodeBitmap = studentRepository.generateQRCode(qrCodeValue);
        if (qrCodeBitmap != null) {
            qrCodeImageView.setImageBitmap(qrCodeBitmap);
        } else {
            Toast.makeText(this, "Failed to generate QR code", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Download QR code image to device storage.
     */
    private void downloadQRCode() {
        if (qrCodeBitmap == null) {
            Toast.makeText(this, "No QR code to download", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Create file in Downloads directory
            String fileName = "QR_" + studentId + "_" + System.currentTimeMillis() + ".png";
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File qrFile = new File(downloadsDir, fileName);

            OutputStream outputStream = new FileOutputStream(qrFile);
            qrCodeBitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
            outputStream.flush();
            outputStream.close();

            Toast.makeText(this, "QR code saved to Downloads: " + fileName, Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            // Fallback: save to app cache
            try {
                String fileName = "QR_" + studentId + ".png";
                File cacheDir = getCacheDir();
                File qrFile = new File(cacheDir, fileName);
                OutputStream outputStream = new FileOutputStream(qrFile);
                qrCodeBitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
                outputStream.close();

                Toast.makeText(this, "QR code saved to cache", Toast.LENGTH_SHORT).show();
            } catch (Exception ex) {
                Toast.makeText(this, "Failed to save QR code: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Share QR code image via other apps.
     */
    private void shareQRCode() {
        if (qrCodeBitmap == null) {
            Toast.makeText(this, "No QR code to share", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Save to cache for sharing
            String fileName = "QR_" + studentId + "_share.png";
            File cacheDir = getCacheDir();
            File qrFile = new File(cacheDir, fileName);
            OutputStream outputStream = new FileOutputStream(qrFile);
            qrCodeBitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);
            outputStream.close();

            // Create share intent
            Uri imageUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    qrFile
            );

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("image/png");
            shareIntent.putExtra(Intent.EXTRA_STREAM, imageUri);
            shareIntent.putExtra(Intent.EXTRA_TEXT,
                    "Student QR Code\n" +
                            "Name: " + firstName + " " + lastName + "\n" +
                            "ID: " + studentId + "\n" +
                            "QR Value: " + qrCodeValue);
            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(shareIntent, "Share QR Code via"));
        } catch (Exception e) {
            Toast.makeText(this, "Failed to share QR code", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Regenerate QR code for the student.
     */
    private void regenerateQRCode() {
        Toast.makeText(this, "Regenerating QR code...", Toast.LENGTH_SHORT).show();

        studentRepository.regenerateQRCode(studentId)
                .addOnSuccessListener(aVoid -> {
                    // Get the new QR value from Firestore
                    studentRepository.getStudent(studentId)
                            .addOnSuccessListener(documentSnapshot -> {
                                String newQRValue = documentSnapshot.getString("qrCodeValue");
                                if (newQRValue != null) {
                                    qrCodeValue = newQRValue;
                                    qrValueText.setText("QR: " + qrCodeValue);
                                    generateAndDisplayQR();
                                    Toast.makeText(StudentQRActivity.this,
                                            "QR code regenerated successfully", Toast.LENGTH_SHORT).show();
                                }
                            });
                })
                .addOnFailureListener(e ->
                        Toast.makeText(StudentQRActivity.this,
                                "Failed to regenerate QR: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}