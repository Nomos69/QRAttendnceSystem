package com.qrattendance.system.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.qrattendance.system.R;
import com.qrattendance.system.utils.RoleHelper;

/**
 * LoginActivity - User authentication screen
 *
 * Features:
 * - Email/Password login
 * - Firebase Authentication integration
 * - Remember me option
 * - Sign up option
 * - Role-based routing after login/signup
 * - Auto-creation of Firestore user document
 * - Bootstrap admin role for designated email
 */
public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private EditText emailEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button signupButton;
    private CheckBox rememberMeCheckbox;
    private ProgressBar progressBar;
    private TextView errorTextView;

    // Firebase
    private FirebaseAuth firebaseAuth;
    private RoleHelper roleHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Views
        emailEditText = findViewById(R.id.emailEditText);
        passwordEditText = findViewById(R.id.passwordEditText);
        loginButton = findViewById(R.id.loginButton);
        signupButton = findViewById(R.id.signupButton);
        rememberMeCheckbox = findViewById(R.id.rememberMeCheckbox);
        progressBar = findViewById(R.id.progressBar);
        errorTextView = findViewById(R.id.errorTextView);

        // Initialize Firebase Auth and RoleHelper
        firebaseAuth = FirebaseAuth.getInstance();
        roleHelper = new RoleHelper();

        // Check if user is already logged in - route by role
        FirebaseUser currentUser = firebaseAuth.getCurrentUser();
        if (currentUser != null) {
            Log.d(TAG, "onCreate: User already logged in. UID=" + currentUser.getUid()
                    + ", email=" + currentUser.getEmail());
            routeByRole();
        }

        // Login Button Click Listener
        loginButton.setOnClickListener(v -> performLogin());

        // Signup Button Click Listener
        signupButton.setOnClickListener(v -> performSignup());
    }

    /**
     * Perform login and route user to the appropriate dashboard based on role.
     */
    private void performLogin() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (!validateCredentials(email, password)) {
            return;
        }

        Log.d(TAG, "performLogin: Attempting login for email=" + email);
        errorTextView.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
        setAuthControlsEnabled(false);

        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = firebaseAuth.getCurrentUser();
                        if (user != null) {
                            Log.d(TAG, "performLogin: Auth SUCCESS. UID=" + user.getUid()
                                    + ", email=" + user.getEmail());
                        } else {
                            Log.w(TAG, "performLogin: Auth succeeded but getCurrentUser() is null");
                        }
                        // Ensure user document exists then route
                        routeByRole();
                    } else {
                        Exception ex = task.getException();
                        Log.e(TAG, "performLogin: Auth FAILED for email=" + email, ex);
                        progressBar.setVisibility(View.GONE);
                        setAuthControlsEnabled(true);
                        showError("Login failed: " + getErrorMessage(ex));
                    }
                });
    }

    /**
     * Perform signup: create Firebase Auth account, create Firestore user document,
     * then route to the appropriate dashboard.
     * If Firestore write fails, delete the created auth user and show error.
     */
    private void performSignup() {
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (!validateCredentials(email, password)) {
            return;
        }

        Log.d(TAG, "performSignup: Attempting signup for email=" + email);
        errorTextView.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
        setAuthControlsEnabled(false);

        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser newUser = firebaseAuth.getCurrentUser();
                        if (newUser == null) {
                            Log.e(TAG, "performSignup: Auth succeeded but getCurrentUser() is null");
                            progressBar.setVisibility(View.GONE);
                            setAuthControlsEnabled(true);
                            showError("Signup failed: Please try again.");
                            return;
                        }

                        String uid = newUser.getUid();
                        String userEmail = newUser.getEmail() != null ? newUser.getEmail() : "";

                        // Determine role: admin email gets admin, others get student
                        String role = roleHelper.isAdminEmail(userEmail)
                                ? RoleHelper.ROLE_ADMIN
                                : RoleHelper.ROLE_STUDENT;

                        Log.d(TAG, "performSignup: Auth SUCCESS. UID=" + uid
                                + ", email=" + userEmail + ", assigned role=" + role);
                        Log.d(TAG, "performSignup: Creating Firestore user document at users/" + uid);

                        // Create Firestore user document
                        roleHelper.createUserDocument(uid, userEmail, role)
                                .addOnSuccessListener(aVoid -> {
                                    Log.d(TAG, "performSignup: Firestore document CREATED for UID=" + uid
                                            + ", role=" + role);
                                    Toast.makeText(LoginActivity.this,
                                            "Account created successfully", Toast.LENGTH_SHORT).show();
                                    // Route based on role
                                    Log.d(TAG, "performSignup: Routing to dashboard for role=" + role);
                                    RoleHelper.routeToDashboard(LoginActivity.this, role, true);
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "performSignup: Firestore write FAILED for UID=" + uid
                                            + ". Deleting auth account.", e);
                                    // Firestore write failed - delete the auth user
                                    newUser.delete().addOnCompleteListener(deleteTask -> {
                                        progressBar.setVisibility(View.GONE);
                                        setAuthControlsEnabled(true);
                                        showError("Account setup failed: " + getErrorMessage(e)
                                                + ". Auth account has been removed.");
                                    });
                                });
                    } else {
                        Exception ex = task.getException();
                        Log.e(TAG, "performSignup: Auth FAILED for email=" + email, ex);
                        progressBar.setVisibility(View.GONE);
                        setAuthControlsEnabled(true);
                        showError("Sign up failed: " + getErrorMessage(ex));
                    }
                });
    }

    /**
     * Ensure user document exists in Firestore (for migration of existing users),
     * then route to the appropriate dashboard.
     */
    private void routeByRole() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            Log.e(TAG, "routeByRole: No authenticated user. Redirecting to login.");
            progressBar.setVisibility(View.GONE);
            setAuthControlsEnabled(true);
            showError("No authenticated user found. Please try again.");
            return;
        }

        Log.d(TAG, "routeByRole: Starting ensureUserDocument for UID=" + user.getUid()
                + ", email=" + user.getEmail());
        progressBar.setVisibility(View.VISIBLE);
        setAuthControlsEnabled(false);

        roleHelper.ensureUserDocument()
                .addOnSuccessListener(documentSnapshot -> {
                    Log.d(TAG, "routeByRole: ensureUserDocument SUCCESS");

                    if (documentSnapshot == null || !documentSnapshot.exists()) {
                        Log.e(TAG, "routeByRole: documentSnapshot is null or does not exist");
                        progressBar.setVisibility(View.GONE);
                        setAuthControlsEnabled(true);
                        showError("User document not found after ensure. Please contact support.");
                        firebaseAuth.signOut();
                        return;
                    }

                    String role = documentSnapshot.getString("role");
                    String docEmail = documentSnapshot.getString("email");

                    Log.d(TAG, "routeByRole: Document data — role=" + role + ", email=" + docEmail);

                    if (role == null || role.isEmpty()) {
                        Log.e(TAG, "routeByRole: Role field is null/empty in document for UID="
                                + user.getUid());
                        progressBar.setVisibility(View.GONE);
                        setAuthControlsEnabled(true);
                        showError("Account role not configured. The 'role' field is missing from your user document. "
                                + "Document path: users/" + user.getUid());
                        firebaseAuth.signOut();
                        return;
                    }

                    Log.d(TAG, "routeByRole: Routing to dashboard for role=" + role);
                    progressBar.setVisibility(View.GONE);
                    RoleHelper.routeToDashboard(LoginActivity.this, role, true);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "routeByRole: ensureUserDocument FAILED for UID="
                            + user.getUid(), e);
                    progressBar.setVisibility(View.GONE);
                    setAuthControlsEnabled(true);
                    String detail = e.getMessage() != null ? e.getMessage() : "Unknown error";
                    showError("Failed to load account info: " + detail);
                });
    }

    private boolean validateCredentials(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            showError("Email is required");
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Invalid email address");
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            showError("Password is required");
            return false;
        }

        if (password.length() < 6) {
            showError("Password must be at least 6 characters");
            return false;
        }

        return true;
    }

    private void showError(String message) {
        Log.w(TAG, "showError: " + message);
        errorTextView.setText(message);
        errorTextView.setVisibility(View.VISIBLE);
    }

    private String getErrorMessage(Exception exception) {
        return exception == null || exception.getMessage() == null
                ? "Please try again (no details available)"
                : exception.getMessage();
    }

    private void setAuthControlsEnabled(boolean enabled) {
        loginButton.setEnabled(enabled);
        signupButton.setEnabled(enabled);
        emailEditText.setEnabled(enabled);
        passwordEditText.setEnabled(enabled);
        rememberMeCheckbox.setEnabled(enabled);
    }

    @Override
    protected void onStart() {
        super.onStart();
        // Hide error message when activity starts
        errorTextView.setVisibility(View.GONE);
    }
}