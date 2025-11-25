# Firebase Setup Instructions

Complete guide to setting up Firebase for the Screen Recorder app.

---

## Part 1: Create Firebase Project

### Step 1: Create Project

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Click **"Add project"**
3. Enter project name (e.g., "Screen Recorder App")
4. Click **Continue**
5. (Optional) Enable Google Analytics
6. Click **Create project**
7. Wait for project to be ready, then click **Continue**

---

## Part 2: Add Android App

### Step 2: Register Android App

1. In Firebase Console, click the **Android icon** (or "Add app")
2. Fill in the form:
   - **Android package name**: `com.movsvc` (IMPORTANT: Must match exactly)
   - **App nickname** (optional): "Screen Recorder Android"
   - **Debug signing certificate SHA-1** (optional, skip for now)
3. Click **Register app**

### Step 3: Download Configuration File

1. Click **Download google-services.json**
2. **IMPORTANT**: Move this file to your project:
   ```
   YourProject/
     android/
       app/
         google-services.json  ← Place it here
   ```
3. Click **Next** (you can skip the SDK instructions, we already added them)
4. Click **Continue to console**

---

## Part 3: Enable Firebase Storage

### Step 4: Set Up Cloud Storage

1. In Firebase Console (left sidebar), click **Build** → **Storage**
2. Click **Get started**
3. You'll see a dialog about Security Rules

#### For Development (Test Mode):
- Select **Start in test mode**
- Click **Next**
- Choose a storage location (e.g., `us-central1`)
- Click **Done**

⚠️ **Warning**: Test mode allows anyone to read/write for 30 days. Don't use in production!

#### For Production:
- Select **Start in production mode**
- Click **Next**
- Choose a storage location
- Click **Done**
- We'll configure security rules in the next step

---

## Part 4: Configure Security Rules

### Step 5: Set Storage Security Rules

1. In Firebase Console, go to **Storage** → **Rules** tab

#### Development Rules (Test Mode)

```javascript
rules_version = '2';

service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      // Allow read/write for 30 days (for testing only)
      allow read, write: if request.time < timestamp.date(2025, 12, 31);
    }
  }
}
```

Click **Publish** to save.

#### Production Rules (With Authentication)

**IMPORTANT**: For production, you MUST implement Firebase Authentication first!

```javascript
rules_version = '2';

service firebase.storage {
  match /b/{bucket}/o {
    // Only authenticated users can upload
    match /screen_recordings/{fileName} {
      allow write: if request.auth != null
                   && request.resource.size < 100 * 1024 * 1024  // Max 100MB
                   && request.resource.contentType.matches('video/.*');
      allow read: if request.auth != null;
    }

    // Optional: User-specific folders
    match /users/{userId}/recordings/{fileName} {
      allow write: if request.auth.uid == userId
                   && request.resource.size < 100 * 1024 * 1024;
      allow read: if request.auth.uid == userId;
    }
  }
}
```

Click **Publish** to save.

---

## Part 5: Verify Setup

### Step 6: Test Configuration

1. **Verify google-services.json location**:
   ```bash
   # From project root, this should show the file:
   ls android/app/google-services.json
   ```

2. **Check Firebase Console**:
   - Go to **Project settings** (gear icon) → **General**
   - Scroll to **Your apps** section
   - You should see your Android app listed with package `com.movsvc`

3. **Verify Storage is enabled**:
   - Go to **Storage** in Firebase Console
   - You should see the Files tab (even if empty)
   - Check that Rules tab shows your security rules

---

## Part 6: Optional Enhancements

### Enable Firebase Authentication (Recommended for Production)

1. In Firebase Console, go to **Build** → **Authentication**
2. Click **Get started**
3. Choose a sign-in method:
   - **Email/Password** (simplest)
   - **Google** (recommended)
   - **Anonymous** (for testing)
4. Enable the method and save

#### Install in your app:

```bash
npm install @react-native-firebase/auth
```

#### Example: Add Google Sign-In

```javascript
import auth from '@react-native-firebase/auth';
import { GoogleSignin } from '@react-native-google-signin/google-signin';

// Configure Google Sign-In
GoogleSignin.configure({
  webClientId: 'YOUR_WEB_CLIENT_ID', // From Firebase Console
});

// Sign in
async function onGoogleButtonPress() {
  const { idToken } = await GoogleSignin.signIn();
  const googleCredential = auth.GoogleAuthProvider.credential(idToken);
  return auth().signInWithCredential(googleCredential);
}
```

---

## Troubleshooting

### Common Issues

#### "google-services.json not found"
- Make sure file is in `android/app/` not `android/`
- Check file name is exactly `google-services.json`
- Run `cd android && ./gradlew clean && cd ..` and rebuild

#### "Package name mismatch"
- Verify `android/app/build.gradle` has `namespace "com.movsvc"`
- Verify Firebase Console shows package name `com.movsvc`
- They must match exactly

#### "Storage permission denied"
- Check Storage Rules in Firebase Console
- For testing, use test mode rules
- For production, make sure user is authenticated

#### "Upload fails silently"
- Check device has internet connection
- Check Firebase Storage is enabled
- Look at logs: `npx react-native log-android`
- Verify file path is correct

---

## Security Best Practices

### For Production Apps

1. **Always require authentication**:
   - Implement Firebase Auth before launching
   - Never allow unauthenticated uploads in production

2. **Limit file sizes**:
   ```javascript
   request.resource.size < 100 * 1024 * 1024  // 100MB max
   ```

3. **Validate file types**:
   ```javascript
   request.resource.contentType.matches('video/.*')
   ```

4. **Use user-specific paths**:
   ```javascript
   match /users/{userId}/recordings/{fileName} {
     allow write: if request.auth.uid == userId;
   }
   ```

5. **Implement rate limiting**:
   - Use Cloud Functions to limit uploads per user
   - Track upload counts in Firestore

6. **Set up auto-deletion**:
   ```javascript
   // Cloud Function example
   exports.cleanupOldRecordings = functions.pubsub
     .schedule('every 24 hours')
     .onRun(async (context) => {
       const bucket = admin.storage().bucket();
       const cutoff = Date.now() - 30 * 24 * 60 * 60 * 1000; // 30 days

       const [files] = await bucket.getFiles({
         prefix: 'screen_recordings/'
       });

       for (const file of files) {
         const [metadata] = await file.getMetadata();
         if (new Date(metadata.timeCreated) < cutoff) {
           await file.delete();
         }
       }
     });
   ```

---

## Firebase Console Navigation

Quick reference for finding things in Firebase Console:

- **Project Settings**: Click gear icon (⚙️) next to "Project Overview"
- **Storage**: Left sidebar → Build → Storage
- **Authentication**: Left sidebar → Build → Authentication
- **Usage & Billing**: Left sidebar → Usage and billing
- **Cloud Functions**: Left sidebar → Build → Functions

---

## Cost Management

### Firebase Free Tier (Spark Plan)

- **Storage**: 5 GB
- **Downloads**: 1 GB/day
- **Uploads**: Unlimited (but bandwidth limited)

### Monitor Usage

1. Go to **Usage and billing** in Firebase Console
2. Monitor storage usage
3. Set budget alerts

### Tips to Reduce Costs

1. **Lower video quality** to reduce file sizes
2. **Implement auto-deletion** of old recordings
3. **Compress videos** before upload
4. **Use CDN** for serving files (if needed)

---

## Testing Checklist

Before going to production, verify:

- [ ] `google-services.json` is in correct location
- [ ] Firebase Storage is enabled
- [ ] Storage rules are configured
- [ ] Test upload works
- [ ] Files appear in Firebase Console
- [ ] Download URLs are accessible
- [ ] Firebase Authentication is set up (for production)
- [ ] Security rules require authentication (for production)
- [ ] File size limits are enforced
- [ ] File type validation is in place
- [ ] Auto-deletion is configured (optional)
- [ ] Usage monitoring is set up
- [ ] Budget alerts are configured

---

## Next Steps

1. ✅ Complete this Firebase setup
2. 📱 Run the app and test recording
3. ☁️ Test upload to Firebase
4. 🔒 Implement authentication for production
5. 📊 Monitor usage and costs
6. 🚀 Deploy to production

---

## Support

- **Firebase Documentation**: [https://firebase.google.com/docs](https://firebase.google.com/docs)
- **Storage Security Rules**: [https://firebase.google.com/docs/storage/security](https://firebase.google.com/docs/storage/security)
- **React Native Firebase**: [https://rnfirebase.io](https://rnfirebase.io)

---

**All done!** Your Firebase is configured and ready to receive screen recordings! 🎉
