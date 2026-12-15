# Android Build & Release Guide

## 1. Build Variants Configuration ([`build.gradle.kts`](file:///E:/Ryda/android-v1/app/build.gradle.kts))

RYDA V1 defines two primary build types:

| Property | Debug Variant (`debug`) | Release Variant (`release`) |
| :--- | :--- | :--- |
| **Application ID** | `com.ryda.app` | `com.ryda.app` |
| **`PROD_BASE_URL`** | `""` (Auto-detects emulator `10.0.2.2` vs device `127.0.0.1`) | `"https://api.ryda.bhushanparab.com/api/v1/"` |
| **`IS_PRODUCTION`** | `false` | `true` |
| **Minification (R8)**| Disabled (`isMinifyEnabled = false`) | Configurable (`proguard-rules.pro`) |
| **Signing Config** | Default Debug Keystore | Production Keystore (`release`) |
| **Fail-Closed Verification** | Bypassed | Enforced: Fails Gradle build if signing keys or URLs are missing |

---

## 2. Keystore & Signing Configuration
Release builds require signing credentials defined in `local.properties` or environment variables:

```properties
MAPS_API_KEY=AIzaSy...
RELEASE_STORE_FILE=C:/keys/ryda-release.jks
RELEASE_STORE_PASSWORD=SecretStorePassword123
RELEASE_KEY_ALIAS=ryda_release_key
RELEASE_KEY_PASSWORD=SecretKeyPassword123
```

If these properties are missing during `./gradlew assembleRelease` or `./gradlew bundleRelease`, the build aborts immediately with a `GradleException`.

---

## 3. Build Execution Commands

### Clean Build
```bash
./gradlew clean
```

### Build Debug APK
```bash
./gradlew app:assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```

### Build Production APK
```bash
./gradlew app:assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
```

### Build Android App Bundle (AAB for Google Play Store)
```bash
./gradlew app:bundleRelease
# Output: app/build/outputs/bundle/release/app-release.aab
```

---

## 4. Pre-Release Verification Checklist
- [ ] Version code incremented in `app/build.gradle.kts` (`versionCode = 1`, `versionName = "1.0"`).
- [ ] Production URL verified as `https://api.ryda.bhushanparab.com/api/v1/`.
- [ ] Google Maps API key restricted to production SHA-1 fingerprint in Google Cloud Console.
- [ ] Local tests executed successfully (`./gradlew testDebugUnitTest`).
- [ ] Release AAB verified using Android Studio APK Analyzer for missing symbols or duplicate libraries.
