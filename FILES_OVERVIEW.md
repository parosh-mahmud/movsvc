# Files Overview

Quick reference for what each file does in this project.

---

## Documentation Files

| File | Purpose | When to Read |
|------|---------|--------------|
| **README.md** | Quick overview and quick start | First file to read |
| **INSTALL.md** | Step-by-step installation | Before building the app |
| **QUICKSTART.md** | 5-minute setup guide | When you want to start fast |
| **SETUP.md** | Complete setup instructions | For detailed setup |
| **FIREBASE_SETUP.md** | Firebase configuration guide | When setting up Firebase |
| **CHECKLIST.md** | Pre-launch testing checklist | Before releasing app |
| **PROJECT_SUMMARY.md** | Technical overview | For understanding architecture |
| **FILES_OVERVIEW.md** | This file - file descriptions | When you're lost |

---

## Source Code Files

### JavaScript (React Native)

| File | Purpose | Key Functions |
|------|---------|---------------|
| **App.js** | Main UI component | - User consent flow<br>- Start/stop recording<br>- Upload to Firebase<br>- Display progress |
| **RecordModule.js** | JS bridge to native code | - `startScreenRecording()`<br>- `stopScreenRecording()` |
| **index.js** | React Native entry point | Registers App component |

### Android Native (Kotlin)

| File | Location | Purpose |
|------|----------|---------|
| **ScreenRecorderModule.kt** | `android/app/src/main/java/com/screenrecorderapp/recording/` | React Native bridge<br>Launches MediaProjection intent<br>Handles permission result |
| **ScreenRecorderPackage.kt** | Same directory | Registers native module<br>Package for React Native |
| **RecordingService.kt** | Same directory | Foreground service<br>Screen + audio recording<br>Saves MP4 file |
| **MainActivity.kt** | `android/app/src/main/java/com/movsvc/` | Main activity (auto-generated) |
| **MainApplication.kt** | Same directory | Application class<br>Registers ScreenRecorderPackage |

---

## Configuration Files

### React Native Config

| File | Purpose |
|------|---------|
| **package.json** | NPM dependencies<br>Scripts<br>Project metadata |
| **babel.config.js** | Babel transpiler config |
| **metro.config.js** | Metro bundler config |
| **tsconfig.json** | TypeScript config (optional) |
| **jest.config.js** | Jest testing config |
| **app.json** | App display name |

### Android Config

| File | Purpose |
|------|---------|
| **android/build.gradle** | Project-level Gradle config<br>Google Services plugin<br>Kotlin version |
| **android/app/build.gradle** | App-level Gradle config<br>Dependencies<br>Build settings |
| **android/app/src/main/AndroidManifest.xml** | App permissions<br>Service declarations<br>Activity config |
| **android/gradle.properties** | Gradle settings<br>Memory allocation |
| **android/settings.gradle** | Project modules |

### Firebase Config

| File | Purpose | Source |
|------|---------|--------|
| **android/app/google-services.json** | Firebase project config | Downloaded from Firebase Console |

⚠️ **IMPORTANT**: `google-services.json` is NOT included in repo (gitignored). You must download it from Firebase Console.

---

## Android Directory Structure

```
android/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/
│   │       │   ├── movsvc/
│   │       │   │   ├── MainActivity.kt
│   │       │   │   └── MainApplication.kt
│   │       │   └── screenrecorderapp/
│   │       │       └── recording/
│   │       │           ├── RecordingService.kt
│   │       │           ├── ScreenRecorderModule.kt
│   │       │           └── ScreenRecorderPackage.kt
│   │       ├── res/                   (Resources - icons, strings, etc.)
│   │       └── AndroidManifest.xml
│   ├── build.gradle                   (App-level config)
│   ├── google-services.json           (Firebase - YOU MUST ADD THIS)
│   └── debug.keystore                 (Debug signing key)
├── build.gradle                       (Project-level config)
├── gradle.properties
└── settings.gradle
```

---

## File Dependencies

### What Depends on What

```
App.js
  ↓ uses
RecordModule.js
  ↓ calls
ScreenRecorderModule.kt
  ↓ starts
RecordingService.kt
  ↓ saves to
/storage/emulated/0/Android/data/com.movsvc/files/Movies/
  ↓ uploaded by
App.js (Firebase Storage)
  ↓ stores in
Firebase Cloud Storage
```

### Configuration Dependencies

```
google-services.json
  ↓ required by
com.google.gms.google-services (Gradle plugin)
  ↓ applied in
android/app/build.gradle
  ↓ enables
@react-native-firebase packages
  ↓ used by
App.js (Firebase upload)
```

---

## Key Files by Task

### To Start Recording
- **App.js** - UI and logic
- **RecordModule.js** - JS bridge
- **ScreenRecorderModule.kt** - Launch intent
- **RecordingService.kt** - Actual recording

### To Upload to Firebase
- **App.js** - Upload logic
- **google-services.json** - Firebase config
- **@react-native-firebase/storage** - SDK (in node_modules)

### To Build the App
- **package.json** - Dependencies
- **android/build.gradle** - Project config
- **android/app/build.gradle** - App config
- **android/app/google-services.json** - Firebase config

### To Configure Permissions
- **android/app/src/main/AndroidManifest.xml** - Manifest permissions
- **App.js** - Runtime permission requests

---

## Files You Must Customize

### Required Changes

1. **android/app/google-services.json**
   - Download from Firebase Console
   - Place in correct location
   - **Status**: ⚠️ REQUIRED - app won't build without it

### Optional Customizations

2. **RecordingService.kt** (lines 85-90)
   - Change video quality
   - Change resolution
   - Change bitrate

3. **App.js** (line 73)
   - Change upload folder path
   - Change filename format

4. **android/app/src/main/AndroidManifest.xml**
   - Change app name
   - Change icon

5. **package.json**
   - Change app name
   - Update version

---

## Files Generated at Build Time

These files are auto-generated and should NOT be edited:

```
android/app/build/          (Build outputs)
android/.gradle/            (Gradle cache)
node_modules/               (NPM packages)
.metro-health-check*        (Metro cache)
```

All of these are in `.gitignore` and will be regenerated on build.

---

## File Sizes (Approximate)

| File | Size | Can Delete? |
|------|------|-------------|
| App.js | 7 KB | ❌ No |
| RecordModule.js | 0.5 KB | ❌ No |
| ScreenRecorderModule.kt | 2.5 KB | ❌ No |
| RecordingService.kt | 7 KB | ❌ No |
| google-services.json | 2 KB | ❌ No (must download) |
| node_modules/ | ~500 MB | ✅ Yes (reinstall with npm install) |
| android/build/ | ~100 MB | ✅ Yes (regenerated on build) |
| Documentation/*.md | ~50 KB total | ⚠️ Helpful but optional |

---

## Critical Files Checklist

Before building, verify these files exist:

- [ ] `package.json` (should already exist)
- [ ] `App.js` (should already exist)
- [ ] `RecordModule.js` (should already exist)
- [ ] `android/app/google-services.json` ← **YOU MUST ADD THIS**
- [ ] `android/app/src/main/java/com/screenrecorderapp/recording/ScreenRecorderModule.kt`
- [ ] `android/app/src/main/java/com/screenrecorderapp/recording/ScreenRecorderPackage.kt`
- [ ] `android/app/src/main/java/com/screenrecorderapp/recording/RecordingService.kt`
- [ ] `android/app/src/main/java/com/movsvc/MainApplication.kt` (with ScreenRecorderPackage registered)

---

## Quick Reference

### Need to change video quality?
→ Edit `RecordingService.kt` lines 85-90

### Need to change upload path?
→ Edit `App.js` line 73

### Need to add permissions?
→ Edit `android/app/src/main/AndroidManifest.xml`

### Need to update dependencies?
→ Edit `package.json` then run `npm install`

### Need to see logs?
→ Run `npx react-native log-android`

### Build failing?
→ Check `android/app/google-services.json` exists

### Upload failing?
→ Check Firebase Console → Storage → Rules

---

## File Creation Order

If you were to recreate this project from scratch:

1. `npx react-native init ScreenRecorderApp`
2. `npm install @react-native-firebase/app @react-native-firebase/storage`
3. Create `RecordModule.js`
4. Create `android/app/src/main/java/com/screenrecorderapp/recording/ScreenRecorderModule.kt`
5. Create `ScreenRecorderPackage.kt`
6. Create `RecordingService.kt`
7. Update `MainApplication.kt` to register package
8. Update `AndroidManifest.xml` with permissions and service
9. Update `android/build.gradle` with Google Services plugin
10. Update `android/app/build.gradle` to apply plugin
11. Download and add `google-services.json`
12. Update `App.js` with UI and Firebase logic
13. Run `npm run android`

---

**Now you know where everything is!** 🗂️

For actual setup instructions, see [INSTALL.md](./INSTALL.md) or [QUICKSTART.md](./QUICKSTART.md).
