# Finance Tracker - Setup Guide

## Quick Start Guide

### 1. Prerequisites

Before you begin, ensure you have the following installed:
- **Android Studio**: Hedgehog (2023.1.1) or later
- **JDK**: Version 17
- **Android SDK**: 
  - Minimum SDK: 26 (Android 8.0)
  - Target SDK: 34 (Android 14)
  - Compile SDK: 34

### 2. Firebase Configuration

#### Step 1: Create Firebase Project
1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Add project" or "Create a project"
3. Enter project name: "Finance Tracker" (or your preferred name)
4. Follow the setup wizard (Analytics optional)

#### Step 2: Add Android App
1. In Firebase Console, click "Add app" → Android
2. Enter package name: `com.financetracker.app`
3. App nickname: "Finance Tracker Android"
4. Download `google-services.json`
5. Place file in: `app/google-services.json` (replace the placeholder)

#### Step 3: Enable Firebase Services

**Authentication:**
1. Go to Authentication → Sign-in method
2. Enable "Email/Password"
3. Enable "Google" (download OAuth credentials)

**Firestore Database:**
1. Go to Firestore Database
2. Click "Create database"
3. Start in **test mode** (or production mode with rules)
4. Choose your region (e.g., us-central1)

**Cloud Storage:**
1. Go to Storage
2. Click "Get started"
3. Use default security rules for now

**Cloud Messaging (Optional):**
1. Go to Cloud Messaging
2. Already enabled by default
3. Copy Server Key for push notifications

### 3. Project Setup

#### Clone or Open Project
```bash
# If cloning from Git
git clone <repository-url>
cd finance-tracker

# Open in Android Studio
# File → Open → Select project directory
```

#### Sync Gradle
1. Wait for Android Studio to index files
2. Click "Sync Now" when prompted
3. Let Gradle download all dependencies (may take several minutes)

#### Update Configuration (if needed)
- Check `build.gradle.kts` files for dependency versions
- Ensure `google-services.json` is in the correct location

### 4. Build & Run

#### On Emulator
1. Tools → Device Manager
2. Create Virtual Device (Pixel 6, API 34 recommended)
3. Click Run ▶️ button
4. Select your emulator

#### On Physical Device
1. Enable Developer Options on your phone:
   - Settings → About Phone → Tap "Build Number" 7 times
2. Enable USB Debugging
3. Connect device via USB
4. Click Run ▶️ and select your device

### 5. First Launch

#### Create Account
1. Launch app
2. Click "Register"
3. Enter email and password
4. Click "Create Account"
5. You're logged in!

#### Add First Transaction
1. Click the + FAB button on home screen
2. Select Income or Expense
3. Fill in amount, category, etc.
4. Save

### 6. Firebase Security Rules

#### Firestore Rules (Production)
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
      
      match /{document=**} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
    }
  }
}
```

#### Storage Rules (Production)
```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /users/{userId}/{allPaths=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

## Troubleshooting

### Build Errors

**Problem**: "google-services.json not found"
- **Solution**: Download from Firebase Console and place in `app/` directory

**Problem**: "Duplicate class" errors
- **Solution**: File → Invalidate Caches → Invalidate and Restart

**Problem**: Gradle sync failed
- **Solution**: Check internet connection, update Gradle plugin version

### Runtime Errors

**Problem**: App crashes on launch
- **Solution**: Check Logcat for errors, verify Firebase configuration

**Problem**: "FirebaseApp is not initialized"
- **Solution**: Ensure `google-services.json` is correct and rebuild

**Problem**: Authentication not working
- **Solution**: Verify Firebase Auth is enabled in console

### Biometric Issues

**Problem**: Biometric not available
- **Solution**: Only works on physical devices with biometric hardware

**Problem**: "No biometric features available"
- **Solution**: Ensure device has fingerprint/face unlock enabled in settings

## Development Tips

### Code Structure
```
Finance App (Agent)/
├── app/
│   ├── build.gradle.kts       # App-level build config
│   ├── google-services.json   # Firebase config (REPLACE THIS!)
│   ├── src/main/
│   │   ├── java/com/financetracker/app/
│   │   │   ├── data/          # Database & repositories
│   │   │   ├── domain/        # Business logic
│   │   │   ├── presentation/  # UI (Compose)
│   │   │   ├── di/            # Dependency injection
│   │   │   └── util/          # Utilities
│   │   ├── res/               # Resources
│   │   └── AndroidManifest.xml
│   └── proguard-rules.pro
├── build.gradle.kts           # Project-level build config
└── settings.gradle.kts
```

### Testing Locally
1. Use emulator for UI testing
2. Test offline mode by disabling network
3. Test biometric with emulator fingerprint feature
4. Use Firebase Emulator Suite for local development

### Customization

**Change App Name:**
- Edit `app/src/main/res/values/strings.xml`
- Update `<string name="app_name">Your App Name</string>`

**Change Package Name:**
1. Refactor package in Android Studio
2. Update `applicationId` in `app/build.gradle.kts`
3. Update Firebase console with new package name
4. Download new `google-services.json`

**Change Theme Colors:**
- Edit `app/src/main/java/com/financetracker/app/presentation/theme/Color.kt`
- Modify Material 3 color scheme

## Next Steps

1. ✅ Set up Firebase project
2. ✅ Configure security rules
3. ✅ Build and run app
4. 🔄 Add your first transaction
5. 🔄 Set up budgets
6. 🔄 Explore analytics
7. 🔄 Export your data

## Support & Resources

- **Firebase Documentation**: https://firebase.google.com/docs
- **Jetpack Compose**: https://developer.android.com/jetpack/compose
- **Material Design 3**: https://m3.material.io/
- **Room Database**: https://developer.android.com/training/data-storage/room

## Version Information

- **App Version**: 1.0.0
- **Kotlin Version**: 1.9.20
- **Compose Version**: 2023.10.01
- **Firebase BOM**: 32.6.0
- **Room Version**: 2.6.0

---

Happy coding! 🚀
