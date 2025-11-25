# Screen Recorder App - Complete Setup Guide

This is a complete React Native screen recording app with Firebase Storage integration. It records screen + microphone audio on Android and uploads the recordings to Firebase.

## Features

✅ Screen recording with audio (microphone)
✅ MediaProjection consent dialog (required by Android)
✅ Foreground service with visible notification
✅ Firebase Storage upload with progress tracking
✅ Runtime permission handling
✅ Clean, user-friendly UI

---

## Prerequisites

Before you begin, ensure you have:

- **Node.js** (v18 or higher)
- **React Native CLI** installed globally: `npm install -g react-native-cli`
- **Android Studio** with:
  - Android SDK (API 24 or higher)
  - Android NDK
  - JDK 17 or higher
- **Physical Android device** (emulators may have audio recording restrictions)
- **Firebase project** created at [https://console.firebase.google.com](https://console.firebase.google.com)

---

## Step 1: Firebase Setup

### 1.1 Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Click "Add project" or select an existing project
3. Follow the setup wizard

### 1.2 Add Android App to Firebase

1. In Firebase Console, click the **Android icon** to add an Android app
2. Register your app with package name: `com.movsvc`
3. Download the `google-services.json` file
4. **IMPORTANT:** Place `google-services.json` in: `android/app/google-services.json`

### 1.3 Enable Firebase Storage

1. In Firebase Console, go to **Storage** (left sidebar)
2. Click "Get Started"
3. Choose **production mode** or **test mode** (for development, test mode is easier)
4. Select a storage location

**Test mode rules** (for development - change before production):
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if request.time < timestamp.date(2025, 12, 31);
    }
  }
}
```

**Production rules** (use authentication):
```
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /screen_recordings/{fileName} {
      allow write: if request.auth != null;
      allow read: if request.auth != null;
    }
  }
}
```

---

## Step 2: Install Dependencies

```bash
# Install npm packages
npm install

# Or if you prefer yarn
yarn install

# Install iOS dependencies (if you plan to support iOS in future)
cd ios && pod install && cd ..
```

---

## Step 3: Verify google-services.json

Make sure you have placed `google-services.json` in the correct location:

```
android/
  app/
    google-services.json  ← Must be here
    build.gradle
    src/
```

---

## Step 4: Build and Run

### On Physical Android Device (Recommended)

1. **Enable Developer Options** on your Android device:
   - Go to Settings → About Phone
   - Tap "Build Number" 7 times
   - Go back to Settings → Developer Options
   - Enable "USB Debugging"

2. **Connect your device** via USB

3. **Verify device is connected**:
   ```bash
   adb devices
   # Should show your device
   ```

4. **Run the app**:
   ```bash
   # Start Metro bundler in one terminal
   npm start

   # In another terminal, run on Android
   npm run android
   ```

### On Android Emulator (Audio may not work)

```bash
npm run android
```

⚠️ **Note**: Emulators often have restrictions on microphone access. Physical devices are strongly recommended.

---

## Step 5: Using the App

### 5.1 First Launch

When you first launch the app:

1. **Give Consent** - Tap the "Give Consent" button
2. **Start Recording** - Tap "Start Recording"
3. The system will show a **MediaProjection consent dialog** - tap "Start now"
4. You'll be asked for **microphone permission** - tap "Allow"
5. A **foreground notification** will appear showing recording is active

### 5.2 Stop Recording

1. Tap **"Stop Recording"** in the app
2. The notification will disappear
3. You'll see the file path of the saved recording

### 5.3 Upload to Firebase

1. After stopping, tap **"Upload to Firebase"**
2. Watch the upload progress (0-100%)
3. Once complete, you'll see a download URL
4. Check Firebase Console → Storage to see your uploaded file

---

## Step 6: Verify Firebase Upload

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Select your project
3. Click **Storage** in the left sidebar
4. Navigate to `screen_recordings/` folder
5. You should see your uploaded MP4 files

---

## Troubleshooting

### Build Errors

**Error: google-services.json not found**
- Solution: Make sure `google-services.json` is in `android/app/` directory

**Error: Package com.screenrecorderapp.recording does not exist**
- Solution: Run `cd android && ./gradlew clean && cd ..` then rebuild

**Kotlin version conflicts**
- Solution: Check that `android/build.gradle` has `kotlinVersion = "2.1.20"`

### Runtime Errors

**MediaProjection permission denied**
- Make sure you tap "Start now" on the system dialog
- Some devices may have restrictions - try a different device

**Microphone permission denied**
- Go to Settings → Apps → ScreenRecorderApp → Permissions
- Manually enable "Microphone" permission

**Recording starts but no audio**
- Verify microphone permission is granted
- Try recording on a physical device (not emulator)
- Check that another app isn't using the microphone

**Upload fails**
- Verify Firebase Storage is enabled
- Check Firebase Storage rules allow writes
- Check internet connection
- Look at logs: `npx react-native log-android`

### Firebase Issues

**Upload permission denied**
- Check Firebase Storage rules
- For testing, use test mode rules (see Step 1.3)
- For production, implement Firebase Authentication

**Download URL not showing**
- Wait for upload to complete (100%)
- Check Firebase Console to verify file was uploaded
- Check app logs for errors

---

## File Structure

```
android/
  app/
    src/main/
      java/com/
        movsvc/
          MainActivity.kt
          MainApplication.kt
        screenrecorderapp/
          recording/
            ScreenRecorderModule.kt      # React Native bridge
            ScreenRecorderPackage.kt     # Package registration
            RecordingService.kt          # Foreground service
      AndroidManifest.xml
    build.gradle
    google-services.json                 # ← Your Firebase config
  build.gradle

App.js                                   # Main UI
RecordModule.js                          # JS bridge to native
package.json
```

---

## Customization

### Change Video Quality

Edit `RecordingService.kt` (around line 85):

```kotlin
setVideoSize(1280, 720)              // Resolution
setVideoEncodingBitRate(5 * 1000 * 1000)  // Bitrate (5 Mbps)
setVideoFrameRate(30)                // FPS
```

### Change Storage Location in Firebase

Edit `App.js` (around line 73):

```javascript
const filename = `screen_recordings/${timestamp}_recording.mp4`;
// Change to:
const filename = `my_custom_folder/${timestamp}_recording.mp4`;
```

### Add User Authentication

For production, you should add Firebase Authentication:

1. Enable Firebase Authentication in Firebase Console
2. Install: `npm install @react-native-firebase/auth`
3. Implement sign-in before allowing recording
4. Update Storage rules to require `request.auth != null`

---

## Testing Checklist

- [ ] App builds successfully
- [ ] Consent button works
- [ ] Start recording shows MediaProjection dialog
- [ ] Microphone permission requested
- [ ] Foreground notification appears during recording
- [ ] Recording stops successfully
- [ ] File path is shown
- [ ] Upload to Firebase works
- [ ] Upload progress shows 0-100%
- [ ] Download URL is displayed
- [ ] File appears in Firebase Console → Storage
- [ ] Downloaded file plays with audio and video

---

## Security & Privacy Notes

### Privacy Compliance

⚠️ **IMPORTANT**: This app records screen and audio. You MUST:

1. **Obtain explicit user consent** before recording
2. **Show clear notification** while recording (implemented)
3. **Comply with local laws** regarding recording (GDPR, CCPA, etc.)
4. **Never record without user knowledge**
5. **Secure uploaded files** - implement authentication
6. **Have a privacy policy** explaining what you record and why

### Production Recommendations

Before releasing to production:

1. **Implement Firebase Authentication**
   - Users must be logged in to upload
   - Associate recordings with user IDs

2. **Secure Storage Rules**
   ```
   match /users/{userId}/recordings/{fileName} {
     allow write: if request.auth.uid == userId;
     allow read: if request.auth.uid == userId;
   }
   ```

3. **Add Upload Encryption** (optional but recommended)
   - Consider encrypting files before upload
   - Store decryption keys securely

4. **Implement Auto-deletion**
   - Set up Cloud Functions to delete old recordings
   - Or implement manual deletion in the app

5. **Rate Limiting**
   - Prevent abuse by limiting uploads per user
   - Use Firebase Functions or Security Rules

---

## Performance Tips

### Reduce APK Size

Add this to `android/app/build.gradle`:

```gradle
android {
    ...
    splits {
        abi {
            enable true
            reset()
            include 'armeabi-v7a', 'arm64-v8a'
            universalApk false
        }
    }
}
```

### Optimize Upload Speed

- Reduce video resolution for faster uploads
- Compress video before upload (requires additional library)
- Use resumable uploads for large files

---

## Next Steps

### Optional Enhancements

1. **Add video preview** before upload
2. **Implement pause/resume** recording
3. **Add video trimming** functionality
4. **Support background recording** (requires additional work)
5. **Add screen annotation** tools (draw while recording)
6. **Implement video compression** to reduce file size
7. **Add sharing** functionality (share download URL)
8. **Create recording history** list

### Example: Add Recording History

```javascript
// Store recording metadata in Firebase Realtime Database or Firestore
import database from '@react-native-firebase/database';

// After upload
await database()
  .ref(`/users/${userId}/recordings/${timestamp}`)
  .set({
    url: downloadURL,
    timestamp: Date.now(),
    duration: recordingDuration,
  });
```

---

## Support & Resources

- **React Native Docs**: [https://reactnative.dev/docs/getting-started](https://reactnative.dev/docs/getting-started)
- **React Native Firebase**: [https://rnfirebase.io](https://rnfirebase.io)
- **Android MediaProjection**: [https://developer.android.com/reference/android/media/projection/MediaProjection](https://developer.android.com/reference/android/media/projection/MediaProjection)
- **Firebase Storage**: [https://firebase.google.com/docs/storage](https://firebase.google.com/docs/storage)

---

## License & Legal

This is a reference implementation. By using this code:

- You agree to comply with all applicable laws regarding recording
- You will obtain proper user consent before any recording
- You will implement appropriate security measures for production use
- You understand that recording without consent may be illegal in your jurisdiction

**Always consult with legal counsel before deploying recording functionality in production.**

---

## Common Questions

**Q: Can I record without showing the notification?**
A: No. Android requires foreground services to show a notification. This is a privacy feature.

**Q: Can I record without the MediaProjection dialog?**
A: No. Android enforces this consent dialog. It cannot be bypassed.

**Q: Does this work on iOS?**
A: No. This implementation is Android-only. iOS has ReplayKit but requires different implementation.

**Q: Can I record other apps' audio?**
A: No. This records microphone audio only. Recording system/app audio requires different approach and may not be possible on all devices.

**Q: How do I reduce file size?**
A: Lower the video resolution, bitrate, or FPS in `RecordingService.kt`. Or compress the video before upload.

**Q: Can I record in the background?**
A: Yes, the foreground service keeps recording even if the app is minimized. The notification remains visible.

---

**You're all set!** 🎉

Run `npm run android` and start recording! Remember to test on a physical device for best results.
