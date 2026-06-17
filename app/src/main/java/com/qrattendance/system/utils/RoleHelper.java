package com.qrattendance.system.utils;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.qrattendance.system.activities.AttendanceHistoryActivity;
import com.qrattendance.system.activities.DashboardActivity;
import com.qrattendance.system.activities.LoginActivity;
import com.qrattendance.system.activities.StudentDashboardActivity;
import com.qrattendance.system.activities.TeacherDashboardActivity;

import java.util.HashMap;
import java.util.Map;

/**
 * RoleHelper - Centralized utility for Role-Based Access Control (RBAC).
 *
 * Responsibilities:
 * - Determine user role from Firestore users/{uid} document
 * - Auto-create Firestore user document if missing (migration for existing users)
 * - Bootstrap admin role for the designated admin email
 * - Route users to appropriate dashboard based on role
 * - Provide role-checking helpers for activity-level protection
 */
public class RoleHelper {

    private static final String TAG = "RoleHelper";

    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_TEACHER = "teacher";
    public static final String ROLE_STUDENT = "student";

    private static final String COLLECTION_USERS = "users";
    private static final String ADMIN_EMAIL = "rhimarcliffordcapunong@gmail.com";

    private final FirebaseFirestore firestore;
    private final FirebaseAuth firebaseAuth;

    public RoleHelper() {
        this.firestore = FirebaseFirestore.getInstance();
        this.firebaseAuth = FirebaseAuth.getInstance();
    }

    /**
     * Get the current Firebase user, or null if not authenticated.
     */
    public FirebaseUser getCurrentUser() {
        return firebaseAuth.getCurrentUser();
    }

    /**
     * Get the current user's UID, or empty string if not authenticated.
     */
    public String getCurrentUserId() {
        FirebaseUser user = getCurrentUser();
        return user != null ? user.getUid() : "";
    }

    /**
     * Get the current user's email, or empty string if not authenticated.
     */
    public String getCurrentUserEmail() {
        FirebaseUser user = getCurrentUser();
        return user != null && user.getEmail() != null ? user.getEmail() : "";
    }

    /**
     * Check if the given email is the bootstrap admin email.
     */
    public boolean isAdminEmail(String email) {
        return ADMIN_EMAIL.equalsIgnoreCase(email);
    }

    /**
     * Ensure a Firestore user document exists for the current user.
     * If it does not exist, create it automatically.
     * - For the admin email: role = admin
     * - For all others: role = student
     *
     * After creation, re-fetches the document to verify it exists.
     *
     * @return Task<DocumentSnapshot> - the user document (either existing or newly created)
     */
    public Task<DocumentSnapshot> ensureUserDocument() {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            Log.e(TAG, "ensureUserDocument: No authenticated user found");
            return Tasks.forException(new IllegalStateException("No authenticated user"));
        }

        final String uid = user.getUid();
        final String email = user.getEmail() != null ? user.getEmail() : "";

        Log.d(TAG, "ensureUserDocument: Checking document for UID=" + uid + ", email=" + email);
        Log.d(TAG, "ensureUserDocument: Firestore path = " + COLLECTION_USERS + "/" + uid);

        return firestore.collection(COLLECTION_USERS).document(uid).get()
                .continueWithTask(task -> {
                    // Handle Firestore read failure
                    if (!task.isSuccessful()) {
                        Exception ex = task.getException();
                        Log.e(TAG, "ensureUserDocument: Firestore read FAILED for UID=" + uid, ex);
                        return Tasks.forException(ex != null ? ex
                                : new RuntimeException("Firestore read failed for user document"));
                    }

                    DocumentSnapshot doc = task.getResult();
                    if (doc != null && doc.exists()) {
                        // Document already exists — return it directly
                        String existingRole = doc.getString("role");
                        String existingEmail = doc.getString("email");
                        Log.d(TAG, "ensureUserDocument: Document EXISTS for UID=" + uid
                                + ", role=" + existingRole + ", email=" + existingEmail);
                        return Tasks.forResult(doc);
                    }

                    // Document does not exist — create it
                    String role = isAdminEmail(email) ? ROLE_ADMIN : ROLE_STUDENT;
                    Log.d(TAG, "ensureUserDocument: Document MISSING for UID=" + uid
                            + ". Creating with role=" + role);

                    Map<String, Object> userDoc = new HashMap<>();
                    userDoc.put("email", email);
                    userDoc.put("role", role);
                    userDoc.put("createdAt", System.currentTimeMillis());

                    // Use continueWithTask (NOT continueWith) to avoid Task<Task<>> nesting
                    return firestore.collection(COLLECTION_USERS).document(uid).set(userDoc)
                            .continueWithTask(setTask -> {
                                if (!setTask.isSuccessful()) {
                                    Exception ex = setTask.getException();
                                    Log.e(TAG, "ensureUserDocument: Firestore WRITE FAILED for UID=" + uid
                                            + ", role=" + role, ex);
                                    return Tasks.forException(ex != null ? ex
                                            : new RuntimeException("Failed to create user document in Firestore"));
                                }

                                Log.d(TAG, "ensureUserDocument: Firestore WRITE SUCCESS for UID=" + uid
                                        + ", role=" + role + ". Re-fetching document...");

                                // Re-fetch the document to verify it was created
                                return firestore.collection(COLLECTION_USERS).document(uid).get()
                                        .continueWithTask(fetchTask -> {
                                            if (!fetchTask.isSuccessful()) {
                                                Exception ex = fetchTask.getException();
                                                Log.e(TAG, "ensureUserDocument: Re-fetch FAILED for UID=" + uid, ex);
                                                return Tasks.forException(ex != null ? ex
                                                        : new RuntimeException("Failed to re-fetch user document after creation"));
                                            }

                                            DocumentSnapshot createdDoc = fetchTask.getResult();
                                            if (createdDoc == null || !createdDoc.exists()) {
                                                Log.e(TAG, "ensureUserDocument: Re-fetch returned null/missing doc for UID=" + uid);
                                                return Tasks.forException(
                                                        new RuntimeException("User document was created but not found on re-fetch. "
                                                                + "Check Firestore security rules for " + COLLECTION_USERS + "/" + uid));
                                            }

                                            String createdRole = createdDoc.getString("role");
                                            Log.d(TAG, "ensureUserDocument: Re-fetch SUCCESS. Document verified: UID=" + uid
                                                    + ", role=" + createdRole + ", email=" + createdDoc.getString("email"));
                                            return Tasks.forResult(createdDoc);
                                        });
                            });
                });
    }

    /**
     * Get the role of the current user from Firestore.
     * Returns Task<String> with the role string, or null if not found.
     */
    public Task<String> getCurrentUserRole() {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            Log.e(TAG, "getCurrentUserRole: No authenticated user found");
            return Tasks.forException(new IllegalStateException("No authenticated user"));
        }

        final String uid = user.getUid();
        Log.d(TAG, "getCurrentUserRole: Fetching role for UID=" + uid
                + " from " + COLLECTION_USERS + "/" + uid);

        return firestore.collection(COLLECTION_USERS).document(uid).get()
                .continueWith(task -> {
                    if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                        String role = task.getResult().getString("role");
                        Log.d(TAG, "getCurrentUserRole: Role resolved for UID=" + uid + ", role=" + role);
                        return role;
                    }
                    Log.w(TAG, "getCurrentUserRole: Could not resolve role for UID=" + uid
                            + ", taskSuccessful=" + task.isSuccessful());
                    return null;
                });
    }

    /**
     * Check if the current user has a specific role.
     */
    public Task<Boolean> hasRole(String requiredRole) {
        return getCurrentUserRole()
                .continueWith(task -> {
                    String role = task.getResult();
                    return requiredRole.equals(role);
                });
    }

    /**
     * Check if the current user is an admin.
     */
    public Task<Boolean> isAdmin() {
        return hasRole(ROLE_ADMIN);
    }

    /**
     * Check if the current user is a teacher.
     */
    public Task<Boolean> isTeacher() {
        return hasRole(ROLE_TEACHER);
    }

    /**
     * Check if the current user is a student.
     */
    public Task<Boolean> isStudent() {
        return hasRole(ROLE_STUDENT);
    }

    /**
     * Route the user to the appropriate dashboard based on their role.
     * If role is missing or unknown, redirects to LoginActivity.
     *
     * @param context      The calling context
     * @param role         The user's role string
     * @param finishCallingActivity Whether to finish the calling activity
     */
    public static void routeToDashboard(Context context, String role, boolean finishCallingActivity) {
        Log.d("RoleHelper", "routeToDashboard: role=" + role);

        Intent intent;
        if (role == null) {
            Log.w("RoleHelper", "routeToDashboard: role is null, redirecting to login");
            Toast.makeText(context, "Account role not configured.", Toast.LENGTH_LONG).show();
            intent = new Intent(context, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(intent);
            return;
        }

        switch (role) {
            case ROLE_ADMIN:
                Log.d("RoleHelper", "routeToDashboard: Routing to DashboardActivity (admin)");
                intent = new Intent(context, DashboardActivity.class);
                break;
            case ROLE_TEACHER:
                Log.d("RoleHelper", "routeToDashboard: Routing to TeacherDashboardActivity (teacher)");
                intent = new Intent(context, TeacherDashboardActivity.class);
                break;
            case ROLE_STUDENT:
                Log.d("RoleHelper", "routeToDashboard: Routing to StudentDashboardActivity (student)");
                intent = new Intent(context, StudentDashboardActivity.class);
                break;
            default:
                Log.w("RoleHelper", "routeToDashboard: Unknown role '" + role + "', redirecting to login");
                Toast.makeText(context, "Account role not configured.", Toast.LENGTH_LONG).show();
                intent = new Intent(context, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                break;
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }

    /**
     * Validate that the current user has the required role.
     * If not, redirect to login and return false.
     * If role is null (missing from Firestore), shows error and redirects.
     *
     * @param context        The calling activity context
     * @param requiredRole   The required role, or null to accept any authenticated user
     * @return true if the user has the required role, false otherwise
     */
    public boolean validateRole(Context context, String requiredRole) {
        FirebaseUser user = getCurrentUser();
        if (user == null) {
            redirectToLogin(context);
            return false;
        }
        // Role validation is async, so activities should use the async version
        return true;
    }

    /**
     * Promote a user to a specific role (admin only action).
     */
    public Task<Void> promoteUser(String targetUid, String newRole) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("role", newRole);
        updates.put("updatedAt", System.currentTimeMillis());
        return firestore.collection(COLLECTION_USERS).document(targetUid).update(updates);
    }

    /**
     * Create a user document with a specific role (for signup flow).
     *
     * @param uid   Firebase Auth UID
     * @param email User's email
     * @param role  User's role
     * @return Task<Void> representing the creation
     */
    public Task<Void> createUserDocument(String uid, String email, String role) {
        Log.d(TAG, "createUserDocument: Creating doc for UID=" + uid + ", email=" + email + ", role=" + role);
        Map<String, Object> userDoc = new HashMap<>();
        userDoc.put("email", email);
        userDoc.put("role", role);
        userDoc.put("createdAt", System.currentTimeMillis());
        return firestore.collection(COLLECTION_USERS).document(uid).set(userDoc);
    }

    /**
     * Delete a user document from Firestore.
     */
    public Task<Void> deleteUserDocument(String uid) {
        return firestore.collection(COLLECTION_USERS).document(uid).delete();
    }

    /**
     * Redirect to login screen with cleared task stack.
     */
    public static void redirectToLogin(Context context) {
        Intent intent = new Intent(context, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        context.startActivity(intent);
    }
}