# Paperclip Android — Offline Foundation

The Android app is being converted from the previous server-dependent WebView wrapper into an on-device application.

## Current implementation

- Native Android workspace screen; no GitHub repository or server URL prompt.
- Local SQLite database stored in the app's private data directory.
- Create, list, and delete local records for Companies, Projects, Agents, and Tasks.
- Activity tab is reserved for the next implementation stage.

## Important scope boundary

This is an offline foundation/MVP shell, **not a complete port of the Paperclip backend**. The original Paperclip server is a Node.js 24.11+ application with PostgreSQL, migrations, runner services, and provider integrations. Those server-dependent capabilities are not available in this Android build yet. The app must not present local records as real remote agent execution.

## Build

Requires JDK 17, Android SDK 35, and Gradle 8.9.

```bash
gradle --no-daemon -p android :app:assembleDebug
```

APK output: `android/app/build/outputs/apk/debug/app-debug.apk`

## Next porting work

1. Add automated Android build and UI smoke checks.
2. Define Android-compatible local domain models and migrations.
3. Port core Paperclip workflows incrementally, with tests for each workflow.
4. Evaluate which agent/provider adapters can safely run on-device versus which require a remote service.
5. Preserve clear offline capability indicators and never silently fake unavailable server features.
