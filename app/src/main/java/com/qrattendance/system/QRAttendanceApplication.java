package com.qrattendance.system;

import android.app.Application;

import com.google.firebase.FirebaseApp;

/**
 * Custom Application class for QR Attendance System
 * 
 * Initialization tasks:
 * - Firebase initialization
 * - Global app configuration
 * - Crash reporting setup
 * - Analytics initialization
 */
public class QRAttendanceApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        FirebaseApp.initializeApp(this);

        // Initialize other libraries
        initializeLibraries();
    }

    /**
     * Initialize third-party libraries
     */
    private void initializeLibraries() {
        // TODO: Add initialization code for:
        // - Glide image loading
        // - Retrofit API client
        // - Database initialization
        // - Crash reporting
    }
}
