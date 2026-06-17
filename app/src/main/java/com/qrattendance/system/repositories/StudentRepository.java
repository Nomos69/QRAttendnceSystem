package com.qrattendance.system.repositories;

import android.graphics.Bitmap;
import android.util.Patterns;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.qrattendance.system.models.AttendanceRecord;
import com.qrattendance.system.models.Student;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * StudentRepository - Handles all Firestore CRUD operations for Student module.
 *
 * Functions:
 * - addStudent() - Create new student record
 * - updateStudent() - Update existing student
 * - deleteStudent() - Soft delete student (set status to inactive)
 * - getStudent() - Get single student by ID
 * - getAllStudents() - Get all active students
 * - getStudentByQRCode() - Find student by QR code value
 * - isStudentIdDuplicate() - Check if student ID already exists
 * - isQRCodeDuplicate() - Check if QR value already exists
 * - generateQRCode() - Generate QR code bitmap from value
 * - generateQRCodeValue() - Generate unique QR code string
 * - getAttendanceHistory() - Get attendance records for a student
 * - getAttendanceStats() - Get attendance statistics
 * - isAttendanceDuplicate() - Check if attendance already marked for today
 * - markAttendance() - Save attendance record
 */
public class StudentRepository {

    private final FirebaseFirestore firestore;
    private final FirebaseAuth firebaseAuth;

    // Collection names
    private static final String COLLECTION_STUDENTS = "students";
    private static final String COLLECTION_ATTENDANCE = "attendance";

    // QR Code dimensions
    private static final int QR_CODE_WIDTH = 512;
    private static final int QR_CODE_HEIGHT = 512;

    public StudentRepository() {
        this.firestore = FirebaseFirestore.getInstance();
        this.firebaseAuth = FirebaseAuth.getInstance();
    }

    /**
     * Add a new student to Firestore.
     *
     * @param student Student object to save
     * @return Task<Void> representing the save operation
     */
    public Task<Void> addStudent(Student student) {
        return firestore.collection(COLLECTION_STUDENTS)
                .document(student.getStudentId())
                .set(student);
    }

    /**
     * Update an existing student record.
     *
     * @param student Student object with updated fields
     * @return Task<Void> representing the update operation
     */
    public Task<Void> updateStudent(Student student) {
        student.setUpdatedAt(System.currentTimeMillis());
        return firestore.collection(COLLECTION_STUDENTS)
                .document(student.getStudentId())
                .set(student);
    }

    /**
     * Soft delete a student by setting status to "inactive".
     *
     * @param studentId The student ID to deactivate
     * @return Task<Void> representing the update operation
     */
    public Task<Void> deleteStudent(String studentId) {
        return firestore.collection(COLLECTION_STUDENTS)
                .document(studentId)
                .update("status", "inactive", "updatedAt", System.currentTimeMillis());
    }

    /**
     * Get a single student by their student ID.
     *
     * @param studentId The student ID to look up
     * @return Task<DocumentSnapshot> containing the student data
     */
    public Task<DocumentSnapshot> getStudent(String studentId) {
        return firestore.collection(COLLECTION_STUDENTS)
                .document(studentId)
                .get();
    }

    /**
     * Get all active students.
     *
     * @return Task<QuerySnapshot> containing all active students
     */
    public Task<QuerySnapshot> getAllStudents() {
        return firestore.collection(COLLECTION_STUDENTS)
                .get();
    }

    /**
     * Find a student by their QR code value.
     *
     * @param qrCodeValue The QR code value to search for
     * @return Task<QuerySnapshot> with matching student documents
     */
    public Task<QuerySnapshot> getStudentByQRCode(String qrCodeValue) {
        return firestore.collection(COLLECTION_STUDENTS)
                .whereEqualTo("qrCodeValue", qrCodeValue)
                .whereEqualTo("status", "active")
                .limit(1)
                .get();
    }

    /**
     * Check if a student ID already exists in the system.
     *
     * @param studentId The student ID to check
     * @return Task<Boolean> true if duplicate exists
     */
    public Task<Boolean> isStudentIdDuplicate(String studentId) {
        return firestore.collection(COLLECTION_STUDENTS)
                .document(studentId)
                .get()
                .continueWith(task -> task.isSuccessful() && task.getResult() != null && task.getResult().exists());
    }

    /**
     * Check if a QR code value already exists.
     *
     * @param qrCodeValue The QR value to check
     * @return Task<Boolean> true if duplicate exists
     */
    public Task<Boolean> isQRCodeDuplicate(String qrCodeValue) {
        return firestore.collection(COLLECTION_STUDENTS)
                .whereEqualTo("qrCodeValue", qrCodeValue)
                .whereEqualTo("status", "active")
                .get()
                .continueWith(task -> task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty());
    }

    /**
     * Generate a QR code Bitmap from a given value using ZXing.
     *
     * @param value The value to encode in the QR code
     * @return Bitmap of the generated QR code, or null on failure
     */
    public Bitmap generateQRCode(String value) {
        try {
            MultiFormatWriter writer = new MultiFormatWriter();
            BitMatrix bitMatrix = writer.encode(value, BarcodeFormat.QR_CODE, QR_CODE_WIDTH, QR_CODE_HEIGHT);
            Bitmap bitmap = Bitmap.createBitmap(QR_CODE_WIDTH, QR_CODE_HEIGHT, Bitmap.Config.RGB_565);
            for (int x = 0; x < QR_CODE_WIDTH; x++) {
                for (int y = 0; y < QR_CODE_HEIGHT; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            return bitmap;
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Generate a unique QR code value for a student.
     * Format: STU<studentId>
     *
     * @param studentId The student ID to base the QR value on
     * @return Formatted QR code value string
     */
    public String generateQRCodeValue(String studentId) {
        return "STU" + studentId.replaceAll("[^a-zA-Z0-9]", "");
    }

    /**
     * Regenerate a new QR code for a student and update Firestore.
     *
     * @param studentId The student ID to regenerate QR for
     * @return Task<Void> representing the update
     */
    public Task<Void> regenerateQRCode(String studentId) {
        String newQRValue = generateQRCodeValue(studentId) + "_" + System.currentTimeMillis();
        Map<String, Object> updates = new HashMap<>();
        updates.put("qrCodeValue", newQRValue);
        updates.put("updatedAt", System.currentTimeMillis());
        return firestore.collection(COLLECTION_STUDENTS)
                .document(studentId)
                .update(updates);
    }

    /**
     * Get attendance history for a specific student.
     *
     * @param studentId The student ID to get history for
     * @return Task<QuerySnapshot> of attendance records
     */
    public Task<QuerySnapshot> getAttendanceHistory(String studentId) {
        return firestore.collection(COLLECTION_ATTENDANCE)
                .whereEqualTo("studentId", studentId)
                .orderBy("date", Query.Direction.DESCENDING)
                .orderBy("scannedAt", Query.Direction.DESCENDING)
                .get();
    }

    /**
     * Get attendance statistics for a student.
     *
     * @param studentId The student ID to get stats for
     * @return Task<Map<String, Integer>> with keys: present, late, absent
     */
    public Task<Map<String, Integer>> getAttendanceStats(String studentId) {
        return firestore.collection(COLLECTION_ATTENDANCE)
                .whereEqualTo("studentId", studentId)
                .get()
                .continueWith(task -> {
                    Map<String, Integer> stats = new HashMap<>();
                    stats.put("present", 0);
                    stats.put("late", 0);
                    stats.put("absent", 0);

                    if (task.isSuccessful() && task.getResult() != null) {
                        for (com.google.firebase.firestore.QueryDocumentSnapshot doc : task.getResult()) {
                            String status = doc.getString("status");
                            if (status != null) {
                                String key = status.toLowerCase();
                                stats.put(key, stats.getOrDefault(key, 0) + 1);
                            }
                        }
                    }
                    return stats;
                });
    }

    /**
     * Check if a student already has an attendance record for today.
     *
     * @param studentId The student ID to check
     * @return Task<Boolean> true if attendance already exists for today
     */
    public Task<Boolean> isAttendanceDuplicate(String studentId) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        return firestore.collection(COLLECTION_ATTENDANCE)
                .whereEqualTo("studentId", studentId)
                .whereEqualTo("date", today)
                .get()
                .continueWith(task -> task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty());
    }

    /**
     * Mark attendance for a student.
     *
     * @param attendanceRecord The attendance record to save
     * @return Task<Void> representing the save operation
     */
    public Task<Void> markAttendance(AttendanceRecord attendanceRecord) {
        return firestore.collection(COLLECTION_ATTENDANCE)
                .document(attendanceRecord.getAttendanceId())
                .set(attendanceRecord);
    }

    /**
     * Validate student input fields.
     *
     * @param studentId  Student ID
     * @param firstName  First name
     * @param lastName   Last name
     * @param gradeLevel Grade level
     * @param section    Section
     * @return Error message string, or null if validation passes
     */
    public String validateStudentInput(String studentId, String firstName, String lastName,
                                       String gradeLevel, String section) {
        if (isEmpty(studentId)) return "Student ID is required";
        if (isEmpty(firstName)) return "First name is required";
        if (isEmpty(lastName)) return "Last name is required";
        if (isEmpty(gradeLevel)) return "Grade level is required";
        if (isEmpty(section)) return "Section is required";
        return null; // No errors
    }

    /**
     * Validate parent contact number (Philippine mobile number format).
     *
     * @param contact The contact number to validate
     * @return Error message string, or null if valid
     */
    public String validateParentContact(String contact) {
        if (isEmpty(contact)) return null; // Optional field
        // Philippine mobile: starts with 09, followed by 9 digits
        if (!contact.matches("^09\\d{9}$")) {
            return "Invalid phone number. Use format: 09XXXXXXXXX";
        }
        return null;
    }

    /**
     * Validate parent email address.
     *
     * @param email The email to validate
     * @return Error message string, or null if valid
     */
    public String validateParentEmail(String email) {
        if (isEmpty(email)) return null; // Optional field
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Invalid email address";
        }
        return null;
    }

    /**
     * Get the current teacher/admin user ID from Firebase Auth.
     *
     * @return The current user's UID, or empty string if not authenticated
     */
    public String getCurrentUserId() {
        if (firebaseAuth.getCurrentUser() != null) {
            return firebaseAuth.getCurrentUser().getUid();
        }
        return "";
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}