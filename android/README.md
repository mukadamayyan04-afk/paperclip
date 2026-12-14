# Paperclip Android Client

This is a lightweight Android WebView client for a separately hosted Paperclip instance.

## Build

Requires JDK 17, Android SDK 35, and Gradle 8.9.

```bash
gradle --no-daemon -p android :app:assembleDebug
```

APK output: `android/app/build/outputs/apk/debug/app-debug.apk`

## Connect

Install the APK, enter the reachable Paperclip server URL, and tap **Connect to Paperclip**. The server must already be running. The APK does not bundle the Node.js server or database.

Use HTTPS for remote deployments. Cleartext HTTP is enabled to support private LAN development servers; do not expose an unauthenticated server to the public internet.
