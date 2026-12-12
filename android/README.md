# VGMTrans for Android

This directory contains the first Android application shell for the VGMTrans core.

## Current scope

- Native Android application module (Java UI + C++20 JNI).
- Android Storage Access Framework file picker.
- Copies the selected document into app cache, then passes the private file path to the native scanner.
- Builds the existing `vgmtranscore` target with Qt and the desktop shell disabled.

This is an initial porting milestone, not a feature-complete Android release. The desktop Qt interface is not reused. Collection browsing, playback, conversion/export UI, persistent document access and device testing remain follow-up work.

## Build

Requirements: Android Studio or command-line Android SDK, JDK 17, Android NDK, CMake 3.22.1, and Gradle 8.9 or compatible.

From this directory:

```bash
gradle :app:assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

The repository's Git submodules must be initialized before building:

```bash
git submodule update --init --recursive
```

## ABI targets

The initial Gradle configuration enables `arm64-v8a`, `armeabi-v7a`, and `x86_64`. Device compatibility and dependency support must be verified by CI/device builds before publishing APKs.
