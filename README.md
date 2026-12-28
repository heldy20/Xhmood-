# XHMOOD

Android application scaffold for rooted-device diagnostics and local test-profile notes.

- Application ID / namespace: `com.xhmood.app`
- Language: Java 17
- Minimum SDK: API 31 (Android 12)
- Compile / target SDK: 35
- UI: dark, native Android widgets, no third-party runtime dependencies

## Implemented

- Read-only root access check using `su -c id`; root is confirmed only when exit code is zero and output contains `uid=0`.
- Device/build information display.
- Local Profile Lab stored in app-private SharedPreferences. It does not change Android properties, framework state, or other apps.

## Build

Requires JDK 17, Android SDK Platform 35, and Android Gradle Plugin 8.6.1 (Gradle 8.7 recommended).

```bash
gradle --version
gradle assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`.

No APK is included unless a successful Android build produces it.

## Build APK through GitHub Actions

Open **Actions → Build XHMOOD APK → Run workflow**. The workflow installs Java 17, Gradle 8.7, and Android SDK platform 35, builds the debug APK, and publishes it as the `XHMOOD-debug-apk` artifact. Download the artifact from the completed workflow run.

This project provides local diagnostics and notes only; it does not implement system-wide identity spoofing or bypass third-party app security checks.
