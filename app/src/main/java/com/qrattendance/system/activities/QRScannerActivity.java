package com.qrattendance.system.activities;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanIntentResult;
import com.journeyapps.barcodescanner.ScanOptions;
import com.google.android.material.appbar.MaterialToolbar;
import com.qrattendance.system.R;
import com.qrattendance.system.models.AttendanceRecord;
import com.qrattendance.system.models.Student;
import com.qrattendance.system.repositories.StudentRepository;
import com.qrattendance.system.utils.RoleHelper;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

/**
 * QRScannerActivity - Scan student QR codes for attendance
 *
 * Features:
 * - Scan QR codes using device camera
 * - Supports JSON QR format: {"uid":"USER_UID","studentId":"STUDENT_ID"}
 * - Supports legacy QR format (plain text qrCodeValue)
 * - Find student by QR code value in Firestore
 * - Prevent duplicate attendance for same day
 * - Mark attendance as Present, Late, or Absent
 * - Save attendance to Firestore with real data
 * - Role validation: only teachers and admins can access
 */
public class QRScannerActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_REQUEST = 100;
    private Button scanButton;
    private Button markPresentButton;
    private Button markLateButton;
    private Button markAbsentButton;
    private TextView scannedStudentText;
    private TextView scanStatusText;

    private String scannedQRValue = "";
    private String currentStudentId = "";
    private String currentStudentName = "";
    private String scannedUid = "";

    private StudentRepository studentRepository;
    private RoleHelper roleHelper;
    private FirebaseFirestore firebaseFirestore;
    private final ActivityResultLauncher<ScanOptions> qrScanLauncher =
            registerForActivityResult(new ScanContract(), this::handleScanResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        // Initialize Repository and helpers
        studentRepository = new StudentRepository();
        roleHelper = new RoleHelper();
        firebaseFirestore = FirebaseFirestore.getInstance();

        // Set up Toolbar with back navigation
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        // Validate role - teachers and admins can scan
        validateAccess();

        // Initialize Views
        scanButton = findViewById(R.id.scanButton);
        markPresentButton = findViewById(R.id.markPresentButton);
        markLateButton = findViewById(R.id.markLateButton);
        markAbsentButton = findViewById(R.id.markAbsentButton);
        scannedStudentText = findViewById(R.id.scannedStudentText);
        scanStatusText = findViewById(R.id.scanStatusText);

        // Button Click Listeners
        scanButton.setOnClickListener(v -> startQRScan());
        markPresentButton.setOnClickListener(v -> markAttendance("present"));
        markLateButton.setOnClickListener(v -> markAttendance("late"));
        markAbsentButton.setOnClickListener(v -> markAttendance("absent"));

        // Check camera permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA},
                    CAMERA_PERMISSION_REQUEST);
        }
    }

    /**
     * Validate that the current user has teacher or admin role.
     */
    private void validateAccess() {
        if (firebaseFirestore == null) return;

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
     * Start QR code scanning with ZXing.
     */
    private void startQRScan() {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        options.setPrompt("Scan Student QR Code");
        options.setCameraId(0);
        options.setBeepEnabled(true);
        options.setBarcodeImageEnabled(false);
        qrScanLauncher.launch(options);
    }

    /**
     * Handle QR scan result.
     * Supports both JSON format: {"uid":"USER_UID","studentId":"STUDENT_ID"}
     * and legacy plain text format.
     */
    private void handleScanResult(ScanIntentResult result) {
        if (result.getContents() == null) {
            Toast.makeText(this, "Scan cancelled", Toast.LENGTH_SHORT).show();
            return;
        }

        scannedQRValue = result.getContents();
        scanStatusText.setText("Looking up student...");

        // Try to parse as JSON
        String qrUid = null;
        String qrStudentId = null;
        try {
            JSONObject json = new JSONObject(scannedQRValue);
            qrUid = json.optString("uid", null);
            qrStudentId = json.optString("studentId", null);
        } catch (Exception e) {
            // Not JSON, treat as legacy plain text QR value
        }

        if (qrUid != null && !qrUid.isEmpty()) {
            // JSON QR format - look up by uid in users collection, then find student
            scannedUid = qrUid;
            lookupStudentByUidOrStudentId(qrUid, qrStudentId);
        } else {
            // Legacy format - look up by qrCodeValue in students collection
            lookupStudentByQRCode(scannedQRValue);
        }
    }

    /**
     * Look up student by Firebase UID (from JSON QR) or studentId.
     */
    private void lookupStudentByUidOrStudentId(String uid, String studentId) {
        // First try to find the student directly by studentId if provided
        if (studentId != null && !studentId.isEmpty()) {
            studentRepository.getStudent(studentId)
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            Student student = documentSnapshot.toObject(Student.class);
                            if (student != null && "active".equals(student.getStatus())) {
                                setCurrentStudent(student.getStudentId(), student.getFullName());
                                return;
                            }
                        }
                        // Student not found by studentId, try by UID as document ID
                        tryLookupByUid(uid);
                    })
                    .addOnFailureListener(e -> tryLookupByUid(uid));
        } else {
            tryLookupByUid(uid);
        }
    }

    /**
     * Try to find student by Firebase UID as document ID in students collection.
     */
    private void tryLookupByUid(String uid) {
        firebaseFirestore.collection("students").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        Student student = documentSnapshot.toObject(Student.class);
                        if (student != null && "active".equals(student.getStatus())) {
                            setCurrentStudent(student.getStudentId(), student.getFullName());
                            return;
                        }
                    }
                    // Not found - show error
                    Toast.makeText(QRScannerActivity.this,
                            "No student found for this QR code", Toast.LENGTH_LONG).show();
                    scannedStudentText.setText("Unknown QR Code");
                    scanStatusText.setText("Scan failed: No matching student");
                    resetScan();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(QRScannerActivity.this,
                            "Error looking up student: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    scannedStudentText.setText("Error occurred");
                    scanStatusText.setText("Scan failed");
                    resetScan();
                });
    }

    /**
     * Look up student by legacy QR code value.
     */
    private void lookupStudentByQRCode(String qrCodeValue) {
        studentRepository.getStudentByQRCode(qrCodeValue)
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots.isEmpty()) {
                        Toast.makeText(QRScannerActivity.this,
                                "No student found with this QR code", Toast.LENGTH_LONG).show();
                        scannedStudentText.setText("Unknown QR Code");
                        scanStatusText.setText("Scan failed: No matching student");
                        resetScan();
                        return;
                    }

                    // Get the first matching student
                    QueryDocumentSnapshot document = (QueryDocumentSnapshot) queryDocumentSnapshots.getDocuments().get(0);
                    Student student = document.toObject(Student.class);

                    if (student == null) {
                        Toast.makeText(QRScannerActivity.this,
                                "Error reading student data", Toast.LENGTH_SHORT).show();
                        resetScan();
                        return;
                    }

                    setCurrentStudent(student.getStudentId(), student.getFullName());
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(QRScannerActivity.this,
                            "Error looking up student: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    scannedStudentText.setText("Error occurred");
                    scanStatusText.setText("Scan failed");
                    resetScan();
                });
    }

    /**
     * Set the current scanned student info.
     */
    private void setCurrentStudent(String studentId, String studentName) {
        currentStudentId = studentId;
        currentStudentName = studentName != null ? studentName : "Unknown";

        scannedStudentText.setText("Student: " + currentStudentName + " (" + currentStudentId + ")");
        scanStatusText.setText("QR Scanned Successfully");
        Toast.makeText(QRScannerActivity.this,
                "Found: " + currentStudentName, Toast.LENGTH_SHORT).show();
    }

    /**
     * Mark attendance for scanned student with duplicate check.
     *
     * @param status Attendance status (present/late/absent)
     */
    private void markAttendance(String status) {
        if (currentStudentId.isEmpty()) {
            Toast.makeText(this, "Please scan a QR code first", Toast.LENGTH_SHORT).show();
            return;
        }

        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String timeIn = new SimpleDateFormat("hh:mm a", Locale.getDefault()).format(new Date());

        // Check for duplicate attendance for today
        studentRepository.isAttendanceDuplicate(currentStudentId)
                .addOnSuccessListener(isDuplicate -> {
                    if (isDuplicate) {
                        Toast.makeText(QRScannerActivity.this,
                                "Attendance already marked for " + currentStudentName + " today",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    // No duplicate, create attendance record with real data
                    String attendanceId = UUID.randomUUID().toString();
                    AttendanceRecord record = new AttendanceRecord(
                            attendanceId,
                            currentStudentId,
                            currentStudentName,
                            today,
                            timeIn,
                            status
                    );
                    record.setTeacherId(studentRepository.getCurrentUserId());
                    record.setScannedAt(System.currentTimeMillis());

                    // Save to Firestore
                    studentRepository.markAttendance(record)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(QRScannerActivity.this,
                                        "Attendance marked as " + status + " for " + currentStudentName,
                                        Toast.LENGTH_SHORT).show();
                                resetScan();
                            })
                            .addOnFailureListener(e -> {
                                Toast.makeText(QRScannerActivity.this,
                                        "Failed to save attendance: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(QRScannerActivity.this,
                            "Error checking duplicate: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    /**
     * Reset scan state for next student.
     */
    private void resetScan() {
        scannedQRValue = "";
        currentStudentId = "";
        currentStudentName = "";
        scannedUid = "";
        scannedStudentText.setText("No student scanned");
        scanStatusText.setText("Ready to scan");
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}