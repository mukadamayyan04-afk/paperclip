# Paperclip Android — Offline Workspace MVP

The Android app is a native, on-device workspace edition. It does not ask for a Paperclip server URL and does not require a separately running server.

## Implemented local capabilities

- SQLite-backed Companies, Projects, Agent profiles, and Tasks.
- Create, edit, list, and delete local records.
- Search and filter company, project, agent, and task lists by record name or description.
- Link projects to companies and tasks to projects.
- Assign and unassign saved agent profiles to tasks.
- Task workflow: OPEN → IN_PROGRESS → COMPLETED, plus reopen.
- Local Rules Agent commands: create, list, count, assign task, start task, complete task, and help.
- Recent activity history for local agent commands and task/assignment changes.
- Deleting a company, project, or agent clears its dependent links rather than leaving dangling references.
- No Internet permission or cleartext network traffic is enabled in the Android manifest.

## Local Rules Agent examples

```text
help
create company: Example Company
create project: Example Project
create task: Prepare launch plan
create agent: Research Agent
list tasks
count agents
assign task: Prepare launch plan to agent: Research Agent
start task: Prepare launch plan
complete task: Prepare launch plan
```

The agent is deterministic and runs only the supported local commands. Assigning a task to an agent profile is a local assignment record; it does not start an AI agent or a remote process.

## Scope boundary

This is an offline Android workspace MVP, not a complete port of Paperclip's desktop React application or Node.js/PostgreSQL backend. Server-side orchestration, cloud AI providers, agent heartbeats, external connectors, budgets, approval services, remote runners, and other backend-dependent functions are not included. The original desktop/server source remains in the repository.

## Build

Requires JDK 17, Android SDK 35, and Gradle 8.9.

```bash
gradle --no-daemon -p android :app:assembleDebug
```

APK output: `android/app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions workflow: `.github/workflows/android-client.yml`. It builds and uploads the debug APK as the `paperclip-android-debug` artifact.
