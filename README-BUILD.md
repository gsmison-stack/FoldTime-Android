# Build FoldTime APK with GitHub Actions

This project can be built in GitHub's hosted Ubuntu runner, which installs the Android SDK and Gradle for the build.

1. Open the repository's **Actions** tab.
2. Select **Build FoldTime APK** and click **Run workflow** (or push to `main`/`master`).
3. When the run completes, open the run and download the `FoldTime-debug-apk` artifact.
4. Extract `app-debug.apk` and install it on the Samsung Galaxy Z Fold7. You may need to allow installation from that source.

The workflow uses JDK 17, Gradle 8.9, Android SDK Platform 35, and Build Tools 35.0.0.

This is a debug-signed APK for testing, not a Play Store release. FoldTime launches Apple's FaceTime invitation URL in Chrome; it cannot initiate an Apple FaceTime call from a phone number alone.
