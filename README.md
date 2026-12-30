# APK Inspector (APKKiller-fx)

A small Android project that displays local package metadata for the running application.

## Improvements in this revision

- Reworked the main screen into a dark, scrollable diagnostic layout with clearer sections.
- Replaced the MD5 certificate display with SHA-256 fingerprints.
- Added API-level checks and readable fallback messages for signing and install-source details.
- Replaced the whole-file allocation used for CRC calculation with an 8 KB streaming buffer and `java.util.zip.CRC32`.
- Improved null handling and error messages for package metadata.
- Disabled application backup for this package-inspection utility.

## Build

Open the project in Android Studio or AndroidIDE and sync Gradle.

- Android Gradle Plugin: 7.4.2
- Gradle wrapper: 7.6.1
- Compile SDK: 32
- Minimum SDK: 21
- Native build: CMake 3.22.1

The native `killer` library and Whale sources were retained unchanged. This revision focuses on the visible diagnostics screen and Java-side package inspection. A successful Android build has not been verified in this environment.
