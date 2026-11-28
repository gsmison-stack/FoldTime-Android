# FoldTime for Android (V1)

An independent Android launcher for joining Apple FaceTime invitation links. It does not implement Apple's private FaceTime protocol and cannot initiate a FaceTime call from a phone number.

## Features
- Native Android launcher UI
- Accepts pasted FaceTime invitation URLs
- Opens verified `facetime.apple.com` links in Chrome
- Receives shared plain-text links from other apps
- Stores up to five recent invitation links locally
- Handles phone-number input with an explanation that an Apple invitation link is required
- Responsive scrolling layout for foldable devices

## Build APK
Requirements: Android Studio (or Gradle), JDK 17+, Android SDK Platform 35.

1. Open this folder in Android Studio.
2. Allow Gradle sync and install Android SDK Platform 35 if prompted.
3. Select Build > Build Bundle(s) / APK(s) > Build APK(s).
4. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

Package: `com.foldtime.app`
Version: `1.0` (versionCode 1)

## Important
FaceTime links must be created by an Apple user in FaceTime and shared with the Android user. Apple may change its web compatibility requirements. Chrome must be installed and updated.
