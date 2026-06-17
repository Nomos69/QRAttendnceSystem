# QR Attendance System

A complete Android application for managing student attendance using QR code scanning, built with Java, Firebase, and Material Design 3.

## Project Overview

The QR Attendance System is a modern Android application designed for educational institutions to streamline the attendance marking process. Instead of traditional manual attendance, this system uses QR code scanning for quick and efficient attendance management.

## Features

### Core Features
- **User Authentication**: Firebase-based email/password authentication
- **QR Code Scanning**: Scan student QR codes to mark attendance
- **Attendance Management**: Mark students as Present, Late, or Absent
- **Student Management**: Add, edit, and manage student records
- **Attendance Tracking**: View complete attendance history with filters
- **Reports & Analytics**: Generate comprehensive attendance reports
- **Duplicate Prevention**: Automatic prevention of duplicate attendance for same day

### Dashboard Features
- Total Students count
- Present Today count
- Absent Today count
- Late Today count
- Quick navigation to all features

## Technical Stack

- **Language**: Java 17 (Pure Java, No Kotlin)
- **Android SDK**: API 24 (Android 7.0) - API 35 (Android 15)
- **Build System**: Gradle 8.4
- **Architecture**: MVVM-ready structure
- **UI Framework**: Material Design 3
- **Backend**: Firebase Authentication & Firestore
- **QR Code**: ZXing Android Embedded
- **UI Components**: RecyclerView, CardView, ConstraintLayout

## Project Structure

```
QRAttendanceSystem/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/qrattendance/system/
│   │   │   │   ├── activities/
│   │   │   │   │   ├── LoginActivity.java
│   │   │   │   │   ├── DashboardActivity.java
│   │   │   │   │   ├── StudentManagementActivity.java
│   │   │   │   │   ├── QRScannerActivity.java
│   │   │   │   │   ├── AttendanceHistoryActivity.java
│   │   │   │   │   └── ReportsActivity.java
│   │   │   │   ├── models/
│   │   │   │   │   ├── Student.java
│   │   │   │   │   ├── Attendance.java
│   │   │   │   │   └── User.java
│   │   │   │   └── adapters/
│   │   │   │       └── (RecyclerView adapters)
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   ├── values/
│   │   │   │   ├── xml/
│   │   │   │   └── drawable/
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   ├── build.gradle
│   └── proguard-rules.pro
├── gradle/
│   └── wrapper/
├── build.gradle
├── settings.gradle
├── gradle.properties
├── local.properties.example
├── gradlew
└── gradlew.bat
```

## Installation & Setup

### Prerequisites
1. **JDK 17+** installed
2. **Android SDK 35** installed
3. **VS Code** with Android extensions
4. Git (for version control)

### Step 1: Clone/Download Project
```bash
cd ~/Projects
# Project already created at QRAttendanceSystem
cd QRAttendanceSystem
```

### Step 2: Configure Local Properties
```bash
cp local.properties.example local.properties
# Edit local.properties and set:
# sdk.dir=/path/to/your/Android/Sdk
```

### Step 3: Install Android SDK
```bash
# Download Android SDK from https://developer.android.com/studio
# Or use Android Command Line Tools
# Minimum required:
# - Android SDK Platform 35
# - Android SDK Build-Tools 35.x
# - Android Emulator
```

### Step 4: Setup Firebase (Optional)
1. Create Firebase project at https://console.firebase.google.com
2. Add Android app to your Firebase project
3. Download `google-services.json`
4. Place `google-services.json` in the `app/` directory

Note: The project includes Firebase configurations, but they are marked with TODO comments. Uncomment and add your Firebase configuration for full functionality.

### Step 5: Build Project
```bash
# Make gradlew executable (Linux/Mac)
chmod +x gradlew

# Build debug APK
./gradlew assembleDebug

# Or for a release build
./gradlew assembleRelease

# Build and run on emulator/device
./gradlew installDebug
```

## Development in VS Code

### Recommended Extensions
1. Extension Pack for Java
2. Debugger for Java
3. Test Runner for Java
4. Android Tools (if available)
5. XML

### Build Commands
```bash
# Clean build
./gradlew clean

# Build APK
./gradlew assembleDebug

# Install on device/emulator
./gradlew installDebug

# Run tests
./gradlew test

# Check dependencies
./gradlew dependencies
```

## Database Schema (Firestore)

### Collections

#### 1. students
```json
{
  "studentId": "STU001",
  "fullName": "John Doe",
  "grade": "10th",
  "section": "A",
  "parentName": "Jane Doe",
  "parentContact": "9876543210",
  "qrCodeValue": "uuid-value",
  "createdAt": 1234567890000,
  "updatedAt": 1234567890000
}
```

#### 2. attendance
```json
{
  "attendanceId": "uuid",
  "studentId": "STU001",
  "studentName": "John Doe",
  "date": "2024-06-15",
  "status": "present|late|absent",
  "scannedAt": 1234567890000,
  "checkedInBy": "teacher-uid"
}
```

#### 3. users
```json
{
  "userId": "firebase-uid",
  "email": "teacher@school.com",
  "displayName": "Teacher Name",
  "role": "teacher|admin",
  "schoolName": "School Name",
  "phoneNumber": "1234567890",
  "createdAt": 1234567890000,
  "updatedAt": 1234567890000
}
```

## Key Implementation Areas (TODO)

### 1. Firebase Authentication (LoginActivity.java)
- Uncomment Firebase Auth code
- Implement sign-up functionality
- Add password reset feature

### 2. Firestore Integration (All Activities)
- Implement database queries
- Add data synchronization
- Implement real-time listeners

### 3. QR Code Generation & Scanning (StudentManagementActivity, QRScannerActivity)
- Generate QR codes for students
- Implement QR scan result handling
- Validate scanned data

### 4. RecyclerView Adapters
- Create StudentAdapter
- Create AttendanceAdapter
- Implement item click listeners

### 5. Export Functionality
- Implement CSV export
- Implement PDF export
- Add email sharing

## Dependencies

### Core Android
- androidx.appcompat:appcompat:1.6.1
- androidx.constraintlayout:constraintlayout:2.1.4
- androidx.recyclerview:recyclerview:1.3.2
- androidx.cardview:cardview:1.0.0

### Material Design
- com.google.android.material:material:1.11.0

### Firebase
- com.google.firebase:firebase-auth
- com.google.firebase:firebase-firestore

### QR Code
- com.journeyapps:zxing-android-embedded:4.3.0
- com.google.zxing:core:3.5.2

### Other
- com.google.code.gson:gson:2.10.1
- com.github.bumptech.glide:glide:4.16.0

## API Endpoints & Integration Points

The app is designed to work with Firestore. To integrate with REST APIs:

1. Add Retrofit dependency
2. Create API interfaces
3. Implement API calls in activities
4. Handle responses and errors

## Permissions

The app requires the following permissions (defined in AndroidManifest.xml):
- `INTERNET` - For Firebase connectivity
- `ACCESS_NETWORK_STATE` - Check network status
- `CAMERA` - For QR code scanning
- `WRITE_EXTERNAL_STORAGE` - For file export
- `READ_EXTERNAL_STORAGE` - For file access

## Building for Production

### Release Build
```bash
# Create a signing key (one-time)
keytool -genkey -v -keystore release.keystore -alias qrattendance \
  -keyalg RSA -keysize 2048 -validity 10000

# Build release APK
./gradlew assembleRelease
```

### Obfuscation
Proguard rules are already configured in `app/proguard-rules.pro` for Firebase, ZXing, and Gson libraries.

## Testing

### Unit Tests
```bash
./gradlew test
```

### Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## Troubleshooting

### Common Issues

1. **Build Failed: SDK not found**
   - Set correct `sdk.dir` in local.properties
   - Ensure Android SDK 35 is installed

2. **Firebase Authentication not working**
   - Add google-services.json to app/ directory
   - Enable Authentication in Firebase Console

3. **QR Scanner not opening**
   - Check camera permissions
   - Ensure ZXing library is properly imported

4. **Gradle Sync Issues**
   - Clear gradle cache: `./gradlew clean`
   - Update gradle.properties
   - Invalidate Android Studio cache

## Contributing

When adding new features:
1. Follow the existing package structure
2. Add appropriate TODO comments for Firebase integration
3. Update this README with new features
4. Test on multiple API levels

## Performance Optimization

- Use ProGuard for code obfuscation
- Implement pagination for large datasets
- Use ViewHolder pattern in RecyclerView
- Lazy load images with Glide
- Optimize Firestore queries with proper indexing

## Security Best Practices

1. Never commit `google-services.json` with production keys
2. Use Firebase Security Rules to restrict database access
3. Implement input validation for all user inputs
4. Use HTTPS for all network requests
5. Secure user authentication with Firebase Auth

## License

This project is open source and available under the MIT License.

## Support

For issues, feature requests, or contributions, please contact the development team.

## Future Enhancements

- [ ] Parent notification system
- [ ] SMS/Email alerts for absences
- [ ] Biometric authentication
- [ ] Offline mode with sync
- [ ] Multi-language support
- [ ] Dark mode UI
- [ ] Advanced analytics dashboard
- [ ] Mobile number-based attendance
- [ ] Geolocation-based check-in
- [ ] Staff management module

---

**Last Updated**: June 2024
**Version**: 1.0
**Android Target**: API 35 (Android 15)
