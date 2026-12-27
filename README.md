# DAYORA — Plan Better. Live Better.

Native Android Calendar, Productivity & Life Management Application built with Kotlin, Jetpack Compose, Material Design 3, Room Database, DataStore, Navigation Compose, and WorkManager.

- **Package:** `com.dayora.app`
- **Minimum SDK:** API 26 (Android 8.0 Oreo)
- **Target SDK:** API 35
- **Version:** 1.0.0

## Build `DAYORA_Android.apk` & `DAYORA_Android.aab` Without Installing Android Studio

This project includes a ready-to-run GitHub Actions workflow at `.github/workflows/build-apk.yml`.

1. Create a new GitHub repository and upload/push this project folder.
2. Open the **Actions** tab → select **Build DAYORA Android APK & AAB** → click **Run workflow** (or push to `main`).
3. When the job completes, download both artifacts directly:
   - `DAYORA_Android.apk` (signed installable release APK)
   - `DAYORA_Android.aab` (Google Play App Bundle)

### Optional Custom Signing Secrets (GitHub → Settings → Secrets → Actions)
- `KEYSTORE_BASE64` (base64-encoded `.jks` keystore)
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

If not provided, the workflow automatically generates a fresh RSA-2048 release keystore so you immediately get a valid signed APK.

## Local Build (Android Studio / Command Line)

```bash
gradle :app:assembleRelease
gradle :app:bundleRelease
```

Outputs will be in `app/build/outputs/apk/release/` and `app/build/outputs/bundle/release/`.
