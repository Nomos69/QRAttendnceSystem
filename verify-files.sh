#!/usr/bin/env bash

# QR Attendance System - File Verification Script
# This script verifies all project files are created correctly

echo "================================"
echo "QR Attendance System - File Check"
echo "================================"
echo ""

# Color codes
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Counter
FOUND=0
MISSING=0

# Function to check file existence
check_file() {
    if [ -f "$1" ]; then
        echo -e "${GREEN}✓${NC} $1"
        ((FOUND++))
    else
        echo -e "${RED}✗${NC} $1"
        ((MISSING++))
    fi
}

# Function to check directory existence
check_dir() {
    if [ -d "$1" ]; then
        echo -e "${GREEN}✓${NC} $1/ (directory)"
        ((FOUND++))
    else
        echo -e "${RED}✗${NC} $1/ (directory)"
        ((MISSING++))
    fi
}

echo "Checking Root Files..."
check_file "build.gradle"
check_file "settings.gradle"
check_file "gradle.properties"
check_file "local.properties.example"
check_file "gradlew"
check_file "gradlew.bat"
check_file "README.md"
check_file "SETUP.md"
check_file "IMPLEMENTATION.md"
check_file "PROJECT_STRUCTURE.md"
check_file ".gitignore"
check_file ".gitattributes"

echo ""
echo "Checking Gradle Configuration..."
check_file "gradle/wrapper/gradle-wrapper.properties"
check_dir "gradle/wrapper"

echo ""
echo "Checking App Build Files..."
check_file "app/build.gradle"
check_file "app/proguard-rules.pro"
check_file "app/src/main/AndroidManifest.xml"

echo ""
echo "Checking Java Source Code..."
check_dir "app/src/main/java/com/qrattendance/system"
check_dir "app/src/main/java/com/qrattendance/system/activities"
check_dir "app/src/main/java/com/qrattendance/system/models"
check_dir "app/src/main/java/com/qrattendance/system/adapters"

check_file "app/src/main/java/com/qrattendance/system/QRAttendanceApplication.java"

echo "  Activities:"
check_file "app/src/main/java/com/qrattendance/system/activities/LoginActivity.java"
check_file "app/src/main/java/com/qrattendance/system/activities/DashboardActivity.java"
check_file "app/src/main/java/com/qrattendance/system/activities/StudentManagementActivity.java"
check_file "app/src/main/java/com/qrattendance/system/activities/QRScannerActivity.java"
check_file "app/src/main/java/com/qrattendance/system/activities/AttendanceHistoryActivity.java"
check_file "app/src/main/java/com/qrattendance/system/activities/ReportsActivity.java"

echo "  Models:"
check_file "app/src/main/java/com/qrattendance/system/models/Student.java"
check_file "app/src/main/java/com/qrattendance/system/models/Attendance.java"
check_file "app/src/main/java/com/qrattendance/system/models/User.java"

echo ""
echo "Checking Resources..."
check_dir "app/src/main/res/layout"
check_dir "app/src/main/res/values"
check_dir "app/src/main/res/xml"
check_dir "app/src/main/res/drawable"

echo "  Layouts:"
check_file "app/src/main/res/layout/activity_login.xml"
check_file "app/src/main/res/layout/activity_dashboard.xml"
check_file "app/src/main/res/layout/activity_student_management.xml"
check_file "app/src/main/res/layout/activity_qr_scanner.xml"
check_file "app/src/main/res/layout/activity_attendance_history.xml"
check_file "app/src/main/res/layout/activity_reports.xml"

echo "  Values:"
check_file "app/src/main/res/values/strings.xml"
check_file "app/src/main/res/values/colors.xml"
check_file "app/src/main/res/values/themes.xml"
check_file "app/src/main/res/values/arrays.xml"
check_file "app/src/main/res/values/config.xml"

echo "  XML Config:"
check_file "app/src/main/res/xml/data_extraction_rules.xml"
check_file "app/src/main/res/xml/backup_rules.xml"

echo "  Drawables:"
check_file "app/src/main/res/drawable/ic_launcher.xml"
check_file "app/src/main/res/drawable/ic_launcher_round.xml"

echo ""
echo "Checking Firebase Files..."
check_file "google-services.json.example"

echo ""
echo "================================"
echo -e "${GREEN}Files Found: $FOUND${NC}"
echo -e "${RED}Files Missing: $MISSING${NC}"
echo "================================"

if [ $MISSING -eq 0 ]; then
    echo -e "${GREEN}✓ All files created successfully!${NC}"
    exit 0
else
    echo -e "${YELLOW}⚠ Some files are missing!${NC}"
    exit 1
fi
