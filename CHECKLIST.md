# Pre-Launch Checklist

Use this checklist before building and running the app.

---

## Initial Setup

### 1. Dependencies
- [ ] Node.js installed (v18+)
- [ ] npm or yarn installed
- [ ] Android Studio installed
- [ ] Android SDK installed (API 24+)
- [ ] JDK 17+ installed

### 2. Project Setup
- [ ] Cloned/downloaded project
- [ ] Ran `npm install` successfully
- [ ] No errors in package installation

### 3. Firebase Configuration
- [ ] Created Firebase project
- [ ] Added Android app with package name `com.movsvc`
- [ ] Downloaded `google-services.json`
- [ ] Placed `google-services.json` in `android/app/` directory
- [ ] Enabled Firebase Storage
- [ ] Configured Storage security rules (test mode for development)

### 4. Device Setup
- [ ] Physical Android device connected (or emulator running)
- [ ] USB debugging enabled on device
- [ ] Device shows up in `adb devices`

---

## Pre-Build Verification

### 5. File Structure Check

Verify these files exist:

- [ ] `android/app/google-services.json` ← **CRITICAL**
- [ ] `android/app/src/main/java/com/screenrecorderapp/recording/ScreenRecorderModule.kt`
- [ ] `android/app/src/main/java/com/screenrecorderapp/recording/ScreenRecorderPackage.kt`
- [ ] `android/app/src/main/java/com/screenrecorderapp/recording/RecordingService.kt`
- [ ] `App.js`
- [ ] `RecordModule.js`
- [ ] `package.json` (with Firebase dependencies)

### 6. Configuration Files

Verify these configurations:

- [ ] `android/app/src/main/AndroidManifest.xml` includes:
  - `RECORD_AUDIO` permission
  - `FOREGROUND_SERVICE` permission
  - `FOREGROUND_SERVICE_MEDIA_PROJECTION` permission
  - `RecordingService` declared

- [ ] `android/build.gradle` includes:
  - Google Services plugin: `com.google.gms:google-services`

- [ ] `android/app/build.gradle` includes:
  - Plugin: `com.google.gms.google-services`

- [ ] `MainApplication.kt` includes:
  - Import: `com.screenrecorderapp.recording.ScreenRecorderPackage`
  - Added to packages: `add(ScreenRecorderPackage())`

---

## Build Process

### 7. Clean Build
```bash
cd android
./gradlew clean
cd ..
```
- [ ] Clean completed without errors

### 8. Install Dependencies
```bash
npm install
```
- [ ] All dependencies installed successfully
- [ ] No peer dependency warnings for Firebase packages

### 9. Start Metro
```bash
npm start
```
- [ ] Metro bundler started successfully
- [ ] No bundling errors

### 10. Build & Run
```bash
# In new terminal
npm run android
```
- [ ] Build completed successfully
- [ ] App installed on device
- [ ] App launched without crashes

---

## First Run Testing

### 11. App Launch
- [ ] App opens successfully
- [ ] UI displays correctly
- [ ] No immediate crashes
- [ ] All buttons are visible

### 12. Consent Flow
- [ ] "Give Consent" button works
- [ ] Button changes to "Consent Given ✅"
- [ ] "Start Recording" button becomes enabled

### 13. Recording - Start
- [ ] Tapped "Start Recording"
- [ ] System MediaProjection dialog appears
- [ ] Tapped "Start now" on system dialog
- [ ] Microphone permission dialog appears (first time)
- [ ] Granted microphone permission
- [ ] Foreground notification appears
- [ ] "Stop Recording" button is enabled

### 14. Recording - Active
- [ ] Notification shows "Recording in progress"
- [ ] Can navigate away from app
- [ ] Notification remains visible
- [ ] App doesn't crash during recording

### 15. Recording - Stop
- [ ] Tapped "Stop Recording"
- [ ] Recording stops successfully
- [ ] Notification disappears
- [ ] File path is displayed
- [ ] Alert shows "Recording saved"

### 16. Upload to Firebase
- [ ] "Upload to Firebase" button appears
- [ ] Tapped "Upload to Firebase"
- [ ] Upload progress shows (0-100%)
- [ ] Upload completes successfully
- [ ] Download URL is displayed
- [ ] Alert shows "Upload Complete"

### 17. Firebase Verification
- [ ] Opened Firebase Console
- [ ] Navigated to Storage
- [ ] File appears in `screen_recordings/` folder
- [ ] File name includes timestamp
- [ ] File size is reasonable (not 0 bytes)
- [ ] Can download file from Firebase Console
- [ ] Downloaded file plays correctly with audio and video

---

## Troubleshooting Tests

### 18. Permission Denial Tests
- [ ] Denied screen recording permission → Error message shown
- [ ] Denied microphone permission → Error message shown
- [ ] Permissions can be re-requested

### 19. Edge Case Tests
- [ ] Start recording → Close app → Notification remains
- [ ] Start recording → Kill app → Recording continues
- [ ] Rotate device during recording → No crash
- [ ] Lock screen during recording → Recording continues
- [ ] Switch to another app → Recording continues

### 20. Error Handling
- [ ] Try to start without consent → Shows error
- [ ] Try to stop when not recording → Button disabled
- [ ] Try to upload without recording → Error handled
- [ ] Disconnect internet during upload → Error shown
- [ ] Reconnect and retry upload → Works

---

## Pre-Production Checklist

### 21. Security Review
- [ ] Firebase Authentication implemented
- [ ] Storage rules require authentication
- [ ] File size limits enforced
- [ ] File type validation in place
- [ ] No sensitive data in logs

### 22. Privacy Compliance
- [ ] Privacy policy created
- [ ] User consent flow is clear
- [ ] Notification shows while recording
- [ ] Users can delete their recordings
- [ ] Data retention policy defined

### 23. Performance
- [ ] Video quality is acceptable
- [ ] File sizes are reasonable
- [ ] Upload speed is acceptable
- [ ] Battery usage is reasonable
- [ ] No memory leaks detected

### 24. Release Preparation
- [ ] Updated app version in `build.gradle`
- [ ] Generated signed APK
- [ ] Tested signed APK on multiple devices
- [ ] Play Store listing prepared
- [ ] Screenshots taken
- [ ] Feature graphic created

---

## Known Limitations

Document any limitations you've found:

- [ ] Works on Android only (iOS not supported)
- [ ] Records microphone audio only (not system audio)
- [ ] Requires foreground notification (Android requirement)
- [ ] MediaProjection dialog cannot be bypassed (Android requirement)
- [ ] File storage uses device storage (may fill up)
- [ ] Upload requires internet connection

---

## Success Criteria

All must be ✅ before considering the app ready:

- [ ] App builds without errors
- [ ] App runs on physical device
- [ ] Can record screen successfully
- [ ] Recording includes audio and video
- [ ] Can upload to Firebase
- [ ] File appears in Firebase Console
- [ ] Download URL is accessible
- [ ] Downloaded file plays correctly
- [ ] All permissions are handled properly
- [ ] Error messages are user-friendly
- [ ] No crashes during normal use

---

## Post-Launch Monitoring

After launch, monitor:

- [ ] Firebase Storage usage
- [ ] Upload success rate
- [ ] Crash reports (use Crashlytics)
- [ ] User reviews for issues
- [ ] Server costs

---

## Contact & Support

If you encounter issues:

1. Check `SETUP.md` for detailed troubleshooting
2. Run `npx react-native log-android` to see logs
3. Check Firebase Console for errors
4. Verify all checkboxes above are ✅

---

**Ready to go?** Make sure all critical items are checked! 🚀
