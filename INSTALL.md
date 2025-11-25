# Installation Instructions

Step-by-step installation guide for the Screen Recorder App.

---

## Step 1: Download google-services.json

You **MUST** have a `google-services.json` file from Firebase before proceeding.

### Get the File

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Select your project (or create a new one)
3. Click the **gear icon** ⚙️ → **Project settings**
4. Scroll to **Your apps** section
5. Click **Download google-services.json**

### Place the File

**CRITICAL**: Place `google-services.json` in the correct location:

```
android/
  app/
    google-services.json  ← Place it HERE
```

**NOT here:**
```
android/
  google-services.json    ← WRONG! Will not work
```

---

## Step 2: Install Dependencies

Open a terminal in the project root directory and run:

```bash
npm install
```

This will install all required packages including:
- React Native
- Firebase SDK
- All dev dependencies

**Wait for completion** - this may take 2-5 minutes.

---

## Step 3: Verify Installation

Check that key packages are installed:

```bash
npm list @react-native-firebase/app
npm list @react-native-firebase/storage
```

Both should show version `21.5.0` or similar (not an error).

---

## Step 4: Verify File Structure

Make sure you have all required files:

```bash
# Check if google-services.json exists (CRITICAL!)
ls android/app/google-services.json

# Check if native modules exist
ls android/app/src/main/java/com/screenrecorderapp/recording/*.kt

# Should show:
# - RecordingService.kt
# - ScreenRecorderModule.kt
# - ScreenRecorderPackage.kt
```

If any files are missing, something went wrong.

---

## Step 5: Clean Build (First Time)

Clean any previous build artifacts:

```bash
cd android
./gradlew clean
cd ..
```

On Windows with Git Bash or WSL, use:
```bash
cd android && ./gradlew clean && cd ..
```

---

## Step 6: Start Metro Bundler

Open a **new terminal** and start Metro:

```bash
npm start
```

Leave this terminal running. You should see:
```
Welcome to Metro!
Fast - Scalable - Integrated

...
```

---

## Step 7: Connect Android Device

### Option A: Physical Device (Recommended)

1. **Enable Developer Options**:
   - Settings → About Phone
   - Tap "Build Number" 7 times
   - Go back → Developer Options

2. **Enable USB Debugging**:
   - Developer Options → USB Debugging (ON)

3. **Connect via USB**

4. **Verify connection**:
   ```bash
   adb devices
   # Should show: <device-id>    device
   ```

### Option B: Android Emulator

1. Open Android Studio
2. AVD Manager → Start emulator
3. Wait for emulator to fully boot

4. **Verify**:
   ```bash
   adb devices
   # Should show: emulator-5554   device
   ```

⚠️ **Note**: Physical devices are strongly recommended as emulators may have audio recording limitations.

---

## Step 8: Build and Install

In a **new terminal** (keep Metro running), run:

```bash
npm run android
```

This will:
1. Build the Android app (first time: 3-10 minutes)
2. Install APK on your device
3. Launch the app

### Expected Output

You should see:
```
BUILD SUCCESSFUL in 2m 34s
Installing APK...
Starting the app...
```

And the app should open on your device.

---

## Step 9: Verify App Launch

On your device, you should see:
- App title: "Screen Recorder with Firebase"
- "Give Consent" button
- "Start Recording" button (disabled)
- "Stop Recording" button (disabled)

If you see this, **installation is successful!** 🎉

---

## Troubleshooting Installation

### Error: "google-services.json not found"

**Solution**:
1. Download from Firebase Console
2. Place in `android/app/google-services.json`
3. Run clean build: `cd android && ./gradlew clean && cd ..`
4. Try again: `npm run android`

### Error: "Package com.screenrecorderapp.recording does not exist"

**Solution**:
```bash
cd android
./gradlew clean
cd ..
npm run android
```

### Error: "SDK location not found"

**Solution**:
Create `android/local.properties`:
```
sdk.dir=C:\\Users\\YourName\\AppData\\Local\\Android\\Sdk
```
(Adjust path to your Android SDK location)

### Error: "Task :app:processDebugGoogleServices FAILED"

**Cause**: `google-services.json` is missing or in wrong location

**Solution**:
1. Verify file is in `android/app/google-services.json`
2. Verify file is valid JSON (open in text editor)
3. Re-download from Firebase Console if needed

### Error: "No connected devices"

**Solution**:
```bash
# Check if device is connected
adb devices

# If empty, reconnect device or start emulator

# If device shown with "unauthorized", check phone for USB debugging prompt

# Restart adb if needed
adb kill-server
adb start-server
adb devices
```

### Metro Bundler Won't Start

**Solution**:
```bash
# Reset Metro cache
npx react-native start --reset-cache

# Or manually
rm -rf $TMPDIR/metro-*
rm -rf $TMPDIR/haste-*
```

### Build Takes Too Long

First build can take 5-10 minutes. Subsequent builds are faster (30-60 seconds).

**Speed up future builds**:
1. Keep Android Studio closed (unless debugging)
2. Use `npm run android` instead of building from Android Studio
3. Don't clean unless necessary

### Out of Memory During Build

**Solution**: Increase Gradle memory in `android/gradle.properties`:
```
org.gradle.jvmargs=-Xmx4096m -XX:MaxPermSize=512m -XX:+HeapDumpOnOutOfMemoryError -Dfile.encoding=UTF-8
```

---

## Post-Installation Setup

### Enable Firebase Storage

If you haven't already:

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Select your project
3. Click **Storage** (left sidebar)
4. Click **Get Started**
5. Choose **Test mode** (for development)
6. Click **Done**

See [FIREBASE_SETUP.md](./FIREBASE_SETUP.md) for detailed instructions.

---

## Verify Complete Installation

Run through this checklist:

- [ ] `npm install` completed successfully
- [ ] `google-services.json` is in `android/app/`
- [ ] Device/emulator is connected (`adb devices` shows device)
- [ ] Metro bundler is running (`npm start`)
- [ ] App built successfully (`npm run android`)
- [ ] App launched on device
- [ ] UI displays correctly
- [ ] Firebase Storage is enabled

If all ✅, you're ready to use the app!

---

## Next Steps

1. **Read [QUICKSTART.md](./QUICKSTART.md)** - Learn how to use the app
2. **Read [SETUP.md](./SETUP.md)** - Complete setup guide
3. **Test recording** - Try recording your screen
4. **Test upload** - Upload a recording to Firebase

---

## Getting Help

If you're stuck:

1. Check error message carefully
2. Search for error in this file (Ctrl+F / Cmd+F)
3. Check [SETUP.md](./SETUP.md) troubleshooting section
4. Check [CHECKLIST.md](./CHECKLIST.md) for verification steps
5. Run `npx react-native log-android` to see detailed logs

---

## Common Installation Issues Summary

| Issue | Quick Fix |
|-------|-----------|
| google-services.json not found | Place in `android/app/` |
| Package does not exist | Run `./gradlew clean` |
| No devices | Check `adb devices` |
| Build fails | Clean and retry |
| Metro won't start | Reset cache with `--reset-cache` |
| App won't install | Uninstall old version first |

---

**Installation complete!** Proceed to [QUICKSTART.md](./QUICKSTART.md) to start recording.
