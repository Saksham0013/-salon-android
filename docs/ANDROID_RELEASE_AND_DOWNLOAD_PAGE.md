# Salon Android — Release Signing, Updates & Website Download Page Guide

Your existing website repository (`Saksham0013/salon`) was **not modified** so the live site stays safe.

## 1. Create the Separate `salon-android` Repository
1. On GitHub, create a new repository named `salon-android`.
2. Push this Android project using the AI Studio GitHub panel or Android Studio export.
3. Add these **GitHub Actions Secrets** under *Settings → Secrets and variables → Actions*:
   - `ANDROID_KEYSTORE_BASE64`: Base64-encoded contents of your permanent `.jks` release keystore (`base64 -w 0 release.jks`).
   - `ANDROID_KEYSTORE_PASSWORD`: Keystore password.
   - `ANDROID_KEY_ALIAS`: Signing key alias.
   - `ANDROID_KEY_PASSWORD`: Signing key password.

> **Important**: Never commit `.jks` files or passwords to Git. Always keep a secure offline backup of your release keystore — Android requires every future update to be signed with the exact same key.

## 2. Publishing a New Release (Update Workflow)
1. Increment `versionCode` (e.g., `1 → 2`) and `versionName` (e.g., `"1.0.0" → "1.0.1"`) in `app/build.gradle.kts`.
2. Commit and push a version tag:
   ```bash
   git tag v1.0.1
   git push origin v1.0.1
   ```
3. GitHub Actions (`.github/workflows/android-build.yml`) will run unit tests, build the signed release APK & Google Play AAB, and publish them under **GitHub Releases**.
4. Users update by downloading and approving the new APK in Android (standard Android security requires user confirmation outside managed MDM / Play Store auto-update).

## 3. Adding the Download Page to `Saksham0013/salon`
In your separate website repo, create `client/src/pages/DownloadApp.jsx` and link it to `/download` in `App.jsx` and `Navbar.jsx`. Point the download button to:

```
https://github.com/Saksham0013/salon-android/releases/latest/download/app-release.apk
```

Fetch live version, APK file size, and release date dynamically from GitHub's public API so you never display fake stats or outdated numbers:

```js
const response = await fetch('https://api.github.com/repos/Saksham0013/salon-android/releases/latest');
const release = await response.json();
const apkAsset = release.assets?.find((a) => a.name.endsWith('.apk'));
// apkAsset.browser_download_url -> verified APK download URL
// apkAsset.size -> actual file size in bytes
// release.tag_name -> current release version
// release.published_at -> real release date
```

Display:
- Minimum Android version: **Android 7.0 (API 24)+**
- Installation steps:
  1. Tap **Download APK**.
  2. Open the downloaded `.apk` file.
  3. Allow *Install unknown apps* for your browser if prompted.
  4. Tap **Install** and open **Salon**.
