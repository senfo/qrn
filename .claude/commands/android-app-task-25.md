# Android App — Task 25: Create IConnectivityObserver and ConnectivityObserverImpl

Implement task 25 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 12 — Connectivity

## Task Details
- [ ] 25. Create IConnectivityObserver and ConnectivityObserverImpl
  - Files: `app/src/main/kotlin/com/qrn/core/connectivity/IConnectivityObserver.kt`, `app/src/main/kotlin/com/qrn/core/connectivity/ConnectivityObserverImpl.kt`
  - `IConnectivityObserver` interface: `fun observe(): Flow<ConnectivityStatus>`; `enum class ConnectivityStatus { AVAILABLE, UNAVAILABLE }`
  - `ConnectivityObserverImpl`: `ConnectivityManager.registerDefaultNetworkCallback` (API 24+, within Min SDK 26); wraps callbacks in `callbackFlow { ... awaitClose { unregisterNetworkCallback } }`; emits current status on subscribe
  - _Requirements: R4.3, R4.4_

---

### Group 13 — WorkManager Scheduler

## Implementation Instructions

Use the `spec-task-executor` agent to implement this task.

1. Read the three spec files above for full context.
2. Implement **only this task** — do not proceed to the next task automatically.
3. Follow all project conventions:
   - Kotlin + Jetpack Compose; one `@Composable` per file
   - MVVM + Clean Architecture; domain layer has zero Android imports
   - All Kotlin interface names prefixed with `I` (e.g., `ISolarRepository`)
   - Feature-based package structure under `com.qrn/`
   - Hilt DI; `@HiltViewModel` for ViewModels
   - JUnit5 + Mockk for unit tests; in-memory Room for DAO tests; no UI tests
4. Write tests where specified in the task.
5. Stop after completing this task and summarise what was created/modified.
