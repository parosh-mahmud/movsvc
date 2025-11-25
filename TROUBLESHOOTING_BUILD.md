# Build Troubleshooting Guide

Common build errors and their solutions.

---

## Error: NDK (Side by side) not installed

### Error Message
```
Failed to install the following SDK components:
ndk;27.1.12297006 NDK (Side by side) 27.1.12297006
```

### Solution 1: Let Gradle Install It (Recommended)
Run the build again - Gradle will automatically download and install the NDK:
```bash
cd android
./gradlew clean
cd ..
npm run android
```

This will download ~1GB, so it may take 5-10 minutes on first build.

### Solution 2: Make NDK Optional
If you don't want to wait for the NDK download, you can make it optional:

Edit `android/app/build.gradle` and add this at the top of the `android` block:

```gradle
android {
    // Make NDK optional
    if (project.hasProperty('EXCLUDED_ARCHS')) {
        packagingOptions {
            exclude '**/libc++_shared.so'
        }
    }

    ndkVersion rootProject.ext.ndkVersion
    // ... rest of the config
}
```

### Solution 3: Install via Android Studio
1. Open Android Studio
2. Tools → SDK Manager
3. SDK Tools tab
4. Check "Show Package Details"
5. Find "NDK (Side by side)"
6. Check version 26.1.10909125
7. Click Apply

---

## Error: google-services.json not found

### Error Message
```
File google-services.json is missing
```

### Solution
1. Go to [Firebase Console](https://console.firebase.google.com)
2. Select your project
3. Project Settings → Your apps → Download google-services.json
4. Place in: `android/app/google-services.json`

**Verify location**:
```bash
ls android/app/google-services.json
```

---

## Error: SDK location not found

### Error Message
```
SDK location not found
```

### Solution
Create `android/local.properties` with your SDK path:

**Windows**:
```properties
sdk.dir=C\:\\Users\\YourName\\AppData\\Local\\Android\\Sdk
```

**Mac/Linux**:
```properties
sdk.dir=/Users/yourname/Library/Android/sdk
```

---

## Error: Kotlin version mismatch

### Error Message
```
The Android Gradle plugin supports only Kotlin Gradle plugin version...
```

### Solution
The build.gradle has been updated to use compatible versions:
```gradle
kotlinVersion = "1.9.0"
compileSdkVersion = 34
targetSdkVersion = 34
```

If you still see this error:
```bash
cd android
./gradlew clean
cd ..
npm run android
```

---

## Error: Duplicate class found

### Error Message
```
Duplicate class com.google.android.gms...
```

### Solution
Clean build and reset cache:
```bash
cd android
./gradlew clean
cd ..
rm -rf node_modules
npm install
npm run android
```

---

## Build is Very Slow

### First Build
- First build takes 5-10 minutes (downloading dependencies + NDK)
- Subsequent builds: 30-60 seconds

### Speed Up Builds

**1. Increase Gradle Memory**

Edit `android/gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx4096m -XX:MaxPermSize=512m
org.gradle.daemon=true
org.gradle.parallel=true
org.gradle.configureondemand=true
```

**2. Use Gradle Daemon**
```bash
cd android
./gradlew --daemon
cd ..
```

**3. Don't Clean Unless Necessary**
Only run `./gradlew clean` when you have build errors.

---

## Metro Bundler Issues

### Metro Won't Start
```bash
npx react-native start --reset-cache
```

### Port Already in Use
```bash
# Windows
npx react-native start --port 8082

# Or kill process on port 8081
netstat -ano | findstr :8081
taskkill /PID <pid> /F
```

---

## Firebase Build Errors

### Google Services Plugin Failed
```
Task :app:processDebugGoogleServices FAILED
```

**Causes**:
1. google-services.json missing
2. google-services.json in wrong location
3. Invalid JSON file

**Solution**:
```bash
# Verify file exists
ls android/app/google-services.json

# Verify it's valid JSON (should not show errors)
cat android/app/google-services.json

# Re-download if needed from Firebase Console
```

---

## Device Connection Issues

### No Devices Found
```bash
# Check connected devices
adb devices

# Should show:
# List of devices attached
# <device-id>    device
```

**If empty**:
1. Reconnect USB cable
2. Enable USB debugging on device
3. Accept "Allow USB debugging" on phone
4. Restart adb:
   ```bash
   adb kill-server
   adb start-server
   adb devices
   ```

### Device Shows as "Unauthorized"
- Check your phone for USB debugging authorization dialog
- Tap "Allow" and check "Always allow from this computer"

---

## Clean Build (Nuclear Option)

If nothing else works:

```bash
# 1. Clean Android build
cd android
./gradlew clean
./gradlew cleanBuildCache
cd ..

# 2. Clean Metro cache
npx react-native start --reset-cache

# 3. Clean watchman (Mac/Linux)
watchman watch-del-all

# 4. Clean node modules
rm -rf node_modules
rm -rf package-lock.json
npm install

# 5. Rebuild
npm run android
```

**Windows equivalent**:
```cmd
cd android
gradlew clean
cd ..
rmdir /s /q node_modules
del package-lock.json
npm install
npm run android
```

---

## Still Having Issues?

### Check Logs
```bash
# Android logs
npx react-native log-android

# Build logs with more details
cd android
./gradlew app:installDebug --stacktrace --info
cd ..
```

### Verify Versions
```bash
# Node version (should be 18+)
node --version

# npm version
npm --version

# Java version (should be 17+)
java -version

# React Native CLI
npx react-native --version
```

### Common Version Requirements
- Node.js: 18 or higher
- JDK: 17 or higher
- Android SDK: API 24 (Android 7.0) or higher
- Gradle: 8.x (auto-installed)

---

## Quick Fixes Summary

| Error | Quick Fix |
|-------|-----------|
| NDK not found | Run build again, will auto-install |
| google-services.json | Place in `android/app/` |
| SDK not found | Create `android/local.properties` |
| Build slow | First time is normal (5-10 min) |
| Metro issues | `--reset-cache` |
| Device not found | Check `adb devices` |
| Clean build needed | `./gradlew clean` |

---

## Prevention Tips

1. **Don't clean** unless you have build errors
2. **Keep Android Studio closed** while building (uses less memory)
3. **Use npm run android** instead of building from Android Studio
4. **Keep dependencies updated** but test thoroughly
5. **Use physical device** for testing (faster than emulator)

---

Need more help? Check the main [SETUP.md](./SETUP.md) troubleshooting section.
