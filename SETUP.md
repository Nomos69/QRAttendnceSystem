# QR Attendance System - Quick Start Guide

## Project Setup Checklist

- [ ] JDK 17+ installed
- [ ] Android SDK 35 installed
- [ ] VS Code with Java Extension Pack
- [ ] local.properties configured with SDK path
- [ ] Firebase project created (optional for testing)
- [ ] google-services.json placed in app/ (if using Firebase)

## First Build

```bash
cd /home/rhimar-clifford-capunong/Projects/QRAttendanceSystem
chmod +x gradlew
./gradlew clean
./gradlew assembleDebug
```

## File Structure Overview

```
QRAttendanceSystem/
├── app/src/main/java/com/qrattendance/system/
│   ├── activities/          (6 Activities - all UI screens)
│   ├── models/              (3 Model classes for data)
│   └── adapters/            (RecyclerView adapters - to be created)
├── app/src/main/res/
│   ├── layout/              (6 Activity layouts)
│   ├── values/              (strings, colors, arrays, styles)
│   └── xml/                 (backup rules, data extraction rules)
├── app/src/main/AndroidManifest.xml
├── app/build.gradle         (All dependencies configured)
├── build.gradle             (Root gradle file)
├── settings.gradle          (Project settings)
└── gradle/wrapper/          (Gradle wrapper files)
```

## Next Steps

### 1. Complete Firebase Setup
- Create Firebase project
- Add Android app
- Download google-services.json
- Place in app/ directory
- Uncomment Firebase code in activities

### 2. Create RecyclerView Adapters
Create `app/src/main/java/com/qrattendance/system/adapters/`:
- StudentAdapter.java
- AttendanceAdapter.java

### 3. Implement QR Code Generation
- In StudentManagementActivity: Add QR code generation
- Use ZXing library to create images

### 4. Complete Firestore Integration
- Uncomment TODO blocks in all activities
- Implement database queries
- Add error handling

### 5. Add Data Validation
- Input validation in all forms
- Email format validation
- Phone number validation

### 6. Implement Export Features
- CSV export for attendance
- PDF report generation
- Email sharing functionality

## Building Process

### Debug Build
```bash
./gradlew assembleDebug
# APK location: app/build/outputs/apk/debug/app-debug.apk
```

### Install on Device
```bash
./gradlew installDebug
```

### Run on Emulator
```bash
# First start emulator
emulator -avd MyEmulator &

# Then install
./gradlew installDebug
```

## Gradle Commands

```bash
# Build
./gradlew assemble               # Build all variants
./gradlew assembleDebug          # Build debug APK
./gradlew assembleRelease        # Build release APK

# Install
./gradlew installDebug           # Install debug on device
./gradlew installRelease         # Install release on device

# Test
./gradlew test                   # Run unit tests
./gradlew connectedAndroidTest   # Run instrumented tests

# Clean
./gradlew clean                  # Clean build artifacts

# Lint
./gradlew lint                   # Run lint checks

# Dependencies
./gradlew dependencies           # Show dependency tree
```

## Development Tips

1. **Use Android Emulator**: Easiest way to test without physical device
2. **Enable Verbose Logging**: `adb logcat | grep QRAttendance`
3. **Use Breakpoints**: Debug activities with VS Code debugger
4. **Test Offline First**: Test app logic before Firebase integration
5. **Version Control**: Commit frequently with meaningful messages

## Common Tasks

### Add a New Activity
1. Create Java class in `activities/` package extending `AppCompatActivity`
2. Create layout XML file in `res/layout/`
3. Register in AndroidManifest.xml
4. Add to AndroidManifest.xml navigation

### Add a New Model
1. Create Java class in `models/` package
2. Add required fields and getters/setters
3. Include constructor with Firebase annotations

### Add a New Layout Component
1. Edit XML in `res/layout/`
2. Reference IDs from activity class using findViewById()
3. Or use ViewBinding for better practice

## Testing the App

### Test Login (without Firebase)
- App automatically routes to Dashboard
- Logout returns to Login screen

### Test Dashboard
- Shows sample statistics
- All cards are clickable
- Navigate to other activities

### Test Student Management
- Add student (stored in memory for testing)
- Generate QR (shows toast message)

### Test QR Scanner
- Click "Start QR Scanner"
- Scan or enter QR code
- Mark attendance status

### Test Attendance History
- View filtered records
- Apply date range filters
- Export data

### Test Reports
- Generate reports for date range
- View attendance statistics
- Export report

## Firebase Integration Guide

Once you have google-services.json:

1. **Authentication** - Uncomment in LoginActivity.java
2. **Firestore** - Uncomment queries in all activities
3. **Realtime Updates** - Add listeners for auto-refresh
4. **Error Handling** - Add proper error messages

## Performance Considerations

- Limit Firestore queries
- Use pagination for large lists
- Cache student data locally
- Implement proper image loading
- Use ProGuard for release builds

## Contact & Support

For questions about the project structure:
- Check TODO comments in source files
- Refer to comments in activities
- Review README.md for architecture details

---

**Project Ready for Development!** 🚀
