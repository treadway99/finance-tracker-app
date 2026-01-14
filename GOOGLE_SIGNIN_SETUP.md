# Google Sign-In Setup Guide

## Current Issue
Google Sign-In is not working because the Firebase project is missing the Android OAuth client configuration. Your `google-services.json` only has a web client (type 3), but Android apps need an Android client (type 1).

## Steps to Fix

### 1. Get Your SHA-1 Fingerprint

Run this command in your project terminal:

```powershell
cd "C:\Users\rebir\Desktop\Finance App (Agent)"
.\gradlew signingReport
```

Look for the **SHA-1** fingerprint in the output under `Variant: debug`. It will look like:
```
SHA-1: XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX:XX
```

Copy this SHA-1 value.

### 2. Add SHA-1 to Firebase Console

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Select your project: **financetracker-sco306**
3. Click the gear icon ⚙️ next to "Project Overview" → **Project settings**
4. Scroll down to **Your apps** section
5. Find your Android app: `com.Treadway.FinanceTrackerSCO306`
6. Click **Add fingerprint**
7. Paste your SHA-1 fingerprint
8. Click **Save**

### 3. Enable Google Sign-In

1. In Firebase Console, go to **Authentication** (left sidebar)
2. Click on **Sign-in method** tab
3. Find **Google** in the providers list
4. Click on it to edit
5. Toggle **Enable** to ON
6. Set a **Project support email** (your email)
7. Click **Save**

### 4. Download Updated google-services.json

1. Go back to **Project settings** → **Your apps**
2. Find your Android app
3. Click **Download google-services.json**
4. Replace the current file at:
   ```
   C:\Users\rebir\Desktop\Finance App (Agent)\app\google-services.json
   ```

### 5. Verify the New Configuration

Open the new `google-services.json` and verify it has TWO oauth_client entries:
- One with `"client_type": 1` (Android client) - this is what's missing!
- One with `"client_type": 3` (Web client) - you already have this

Example of what you should see:
```json
"oauth_client": [
  {
    "client_id": "YOUR-PROJECT.apps.googleusercontent.com",
    "client_type": 1,
    "android_info": {
      "package_name": "com.Treadway.FinanceTrackerSCO306",
      "certificate_hash": "YOUR_SHA1_HERE"
    }
  },
  {
    "client_id": "388704436448-unegs6rvh9v2i3kueegp7pofijg41r5v.apps.googleusercontent.com",
    "client_type": 3
  }
]
```

### 6. Rebuild the App

After replacing the `google-services.json`:
1. Clean and rebuild: `.\gradlew clean build`
2. Run the app again
3. Try Google Sign-In

### 7. Testing & Debugging

The app now has improved error logging. After trying to sign in:
1. Check Android Logcat for messages tagged `LoginScreen` and `AuthViewModel`
2. If errors occur, you'll see a Toast message with details
3. Common errors:
   - **Code 10**: SHA-1 not configured or wrong package name
   - **Code 12501**: User cancelled or OAuth client not configured
   - **No ID token**: Web client ID not properly set

## What I Changed

I've updated the code to:
1. ✅ Add detailed logging to track the sign-in flow
2. ✅ Show Toast messages when errors occur (previously silent)
3. ✅ Log the error status codes to help diagnose issues
4. ✅ Check if ID token is received from Google

## Expected Behavior After Fix

1. Tap "Sign in with Google" button
2. Google account picker appears
3. Select your Google account
4. App authenticates with Firebase
5. Successfully logs in and navigates to home screen

## Still Not Working?

If it still doesn't work after following these steps:
1. Share the Logcat output (filter by "LoginScreen" and "AuthViewModel")
2. Verify package name matches: `com.Treadway.FinanceTrackerSCO306`
3. Try with a different Google account
4. Ensure you have internet connection
5. Check if Google Play Services is up to date on your device
