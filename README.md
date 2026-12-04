# UPSC Mission 5000 — Android project

Native Android app for a 5,000 focused-hour study target and a provisional UPSC CSE Prelims 2028 countdown.

## Included
- Offline-first native Android UI
- Cumulative stopwatch with start, pause, resume and reset confirmation
- Persists progress locally using Android SharedPreferences
- Timer continues accumulating while the app is closed and restores when reopened
- Live countdown to the provisional date 28 May 2028
- Required daily average recalculates based on remaining time
- No account, ads, analytics or network permission

## Build your APK online with GitHub Actions (no Android Studio needed)

1. Sign in to [GitHub](https://github.com/) or create a free account.
2. Create a **new repository**. Give it a name such as `upsc-mission-5000`. A public repository is simplest for using GitHub Actions within free usage limits.
3. Upload the **contents of this project folder** to the repository. Make sure `.github/workflows/build-apk.yml` is included. If uploading through the GitHub website, enable display of hidden files or upload the `.github` folder too.
4. Open the repository's **Actions** tab. If prompted, enable workflows.
5. Select **Build UPSC Mission 5000 APK** on the left, then select **Run workflow** and confirm.
6. Wait for the workflow to finish with a green check mark.
7. Open the completed workflow run. At the bottom, under **Artifacts**, download `UPSC-Mission-5000-debug-apk`.
8. Extract the downloaded artifact ZIP. It contains `app-debug.apk`. Transfer that APK to your Android phone and tap it to install. You may need to allow your browser or file manager to install unknown apps.

A build also starts automatically whenever you push a commit to the `main` or `master` branch.

## Local build (optional)
The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21, Gradle 8.9, JDK 17 and Android SDK Platform 35. In a configured environment run:

```bash
gradle --no-daemon :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Notes
- The exam date is a planning assumption, not an official UPSC 2028 announcement. The countdown uses 28 May 2028 (India time); update `examDate` in `MainActivity.kt` when UPSC announces the official date.
- The timer uses the device wall clock to preserve elapsed time across app closures. Keep automatic date/time enabled.
- Data is stored locally on the device. Clearing app data or uninstalling the app will erase progress.
- This workflow creates a **debug APK** for personal installation, not a Play Store release build.
