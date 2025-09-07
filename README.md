# Daily Tracker (Android - Kotlin + Jetpack Compose)

Professional scaffold with:
- Light & Dark theme (auto)
- Splash screen
- Bottom navigation (Home, Workouts, Salat, Tasks, Photos, Profile)
- Room DB scaffolding for workouts, salat, and custom tasks
- Stubs for reminders and Google sign-in/sync

## Build APK in the Cloud (No Android Studio)

**Option A — GitHub Actions (recommended):**
1. Create a new **private** GitHub repo and upload this project.
2. Go to the repo → **Actions** → enable workflows.
3. Push the included workflow at `.github/workflows/android.yml` (already added).
4. Wait for the **Build Android APK** workflow to finish.
5. Download the `app-release.apk` from the **Artifacts** section of the run.

**Option B — Codemagic / Appcircle:**
- Import your GitHub repo and use default Android settings. These services will pick Gradle automatically.

## Notes
- This is a scaffold. You can expand each screen and wire Room DAOs to save progress.
- For Play Store, you must sign the release build with your keystore.

## Added Features (wired)

- Workouts and Salat screens now read/write to the included Room database (simple save/load buttons).
- Calendar screen marks days with completed workouts (last 30 days).
- Streak utility included (utils/StreakUtil.kt) to compute current streak length.
- WorkManager reminder worker and scheduler (reminders/) included. This schedules a one-time demo reminder; adapt for repeating notifications.
- BackupManager stub (backup/BackupManager.kt) added with steps to implement Google Sign-In and Drive upload. You must configure OAuth credentials and implement sign-in in the activity.

### Google Sign-In + Drive backup (next steps)
1. Create an Android OAuth 2.0 client in Google Cloud Console and add SHA-1 fingerprint.
2. Add the google-services.json if using Firebase Auth, or configure Play Services client ID for direct Google Sign-In.
3. Implement the sign-in flow and follow Drive REST docs to upload the exported DB JSON.

### Reminder permissions (Android 13+)
- The app requests POST_NOTIFICATIONS permission; ensure runtime prompt on devices that require it.


## Pro Build & Signing (GitHub Actions)

To produce signed APK and AAB via GitHub Actions:

1. Generate a keystore locally:

```bash
keytool -genkey -v -keystore my-release-key.jks -keyalg RSA -keysize 2048 -validity 10000 -alias my-key-alias
```

2. Convert to base64 and add as secret `KEYSTORE_BASE64`:

```bash
base64 my-release-key.jks > keystore.txt
# copy contents of keystore.txt into GitHub secret KEYSTORE_BASE64
```

3. Add secrets `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` in the repo settings.
4. Run the workflow `Build Android APK & AAB (Signed)` from Actions and download `signed-artifacts`.
