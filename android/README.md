# Paperclip Android — Offline Foundation

The Android app is being converted from the previous server-dependent WebView wrapper into an on-device application.

## Current implementation

- Native Android workspace screen; no GitHub repository or server URL prompt.
- Local SQLite database stored in the app's private data directory.
- Create, list, and delete local records for Companies, Projects, Agents, and Tasks.
- Task workflow states persist in SQLite: OPEN → IN_PROGRESS → COMPLETED, with a reopen action and local activity entries.
- Deterministic on-device Local Rules Agent supports `create`, `list`, `count`, and `help` instructions for those workspace records.
- Local agent activity history is persisted in SQLite with a forward-only database migration.
- Task records can be run as explicit Local Rules Agent instructions; unsupported commands are reported instead of being faked.

## Important scope boundary

This is an offline foundation/MVP shell, **not a complete port of the Paperclip backend**. The original Paperclip server is a Node.js 24.11+ application with PostgreSQL, migrations, runner services, and provider integrations. Those server-dependent capabilities are not available in this Android build yet. The app must not present local records as real remote agent execution.

## Build

Requires JDK 17, Android SDK 35, and Gradle 8.9.

```bash
gradle --no-daemon -p android :app:assembleDebug
```

APK output: `android/app/build/outputs/apk/debug/app-debug.apk`

## Next porting work

1. Add automated Android UI and database migration tests.
2. Expand the local workflow engine with validated, user-approved actions and task filters.
3. Evaluate which original Paperclip agent/provider adapters can safely run on-device versus which require a remote service.
4. Port server-dependent workflows only where Android-compatible equivalents can be tested.
5. Preserve clear offline capability indicators and never silently fake unavailable server features.
