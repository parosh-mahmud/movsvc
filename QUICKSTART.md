# Quick Start Guide

Get the Screen Recorder app running in **5 minutes**!

## Prerequisites

- Node.js installed
- Android Studio installed
- Physical Android device (recommended) or emulator
- Firebase account

---

## 5-Minute Setup

### 1️⃣ Install Dependencies (1 min)

```bash
npm install
```

### 2️⃣ Firebase Setup (2 min)

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Create a new project (or use existing)
3. Click **Add Android app**
   - Package name: `com.movsvc`
   - Download `google-services.json`
4. Place file in: `android/app/google-services.json`
5. In Firebase Console, enable **Storage**:
   - Click Storage → Get Started
   - Choose **Test mode** (for development)

### 3️⃣ Run the App (2 min)

```bash
# Terminal 1: Start Metro
npm start

# Terminal 2: Run on Android
npm run android
```

### 4️⃣ Test Recording

1. Tap **"Give Consent"**
2. Tap **"Start Recording"**
   - Allow screen recording permission (system dialog)
   - Allow microphone permission
3. Tap **"Stop Recording"**
4. Tap **"Upload to Firebase"**
5. Check Firebase Console → Storage to see your file!

---

## Troubleshooting

**Build fails?**
```bash
cd android && ./gradlew clean && cd ..
npm run android
```

**Missing google-services.json?**
- Make sure it's in `android/app/google-services.json` (not `android/`)

**Upload fails?**
- Make sure Firebase Storage is enabled
- Use Test mode rules for development

**Need help?**
See [SETUP.md](./SETUP.md) for detailed instructions.

---

## What's Next?

- Read [SETUP.md](./SETUP.md) for production setup
- Customize video quality in `RecordingService.kt`
- Add Firebase Authentication for security
- Implement auto-deletion of old recordings

---

**That's it! You're recording!** 🎉
