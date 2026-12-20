# ScreenCrop Recorder (prototype)

An isolated Android app project. It is intentionally kept under `android/screencrop-recorder/` on the `feature/screencrop-recorder` branch; it does not alter the existing Vercel apps or their configuration.

## Current status
This is an early full-screen MediaProjection prototype. It requests Android's system screen-capture consent and is intended to save an MP4 recording. It does **not yet** implement selectable rectangular cropping or true single-app-only capture. Android's standard MediaProjection flow captures a display; selecting an app in the picker is system-version dependent, and a post-capture crop pipeline is still required for a region-only output.

## Build
Open this folder in Android Studio or run `gradle assembleDebug` with Android SDK 35 installed. The GitHub Actions workflow builds a debug APK and publishes it as an artifact.


Build workflow: `.github/workflows/build-screencrop-apk.yml` runs on changes to this app branch and uploads a debug APK artifact when the build succeeds.
