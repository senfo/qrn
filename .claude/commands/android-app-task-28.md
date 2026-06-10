# Android App — Task 28: Write SolarNotificationManager unit tests

Implement task 28 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 14 — Notifications

## Task Details
- [ ] 28. Write SolarNotificationManager unit tests
  - File: `app/src/test/kotlin/com/qrn/core/notification/SolarNotificationManagerTest.kt`
  - Mockk `NotificationManagerCompat`, `ISettingsRepository`
  - Test cases: K_STORM fires when kIndex transitions to 4, K_STORM suppressed within 60 min with condition unchanged, K_RECOVERY fires after kIndex drops from 5 to 2, SFI_JUMP fires when delta ≥ 15, FLARE fires for M-class, FLARE fires for X-class, notification toggle disabled suppresses posting, `areNotificationsEnabled() = false` suppresses all
  - _Requirements: R6.1, R6.2, R6.3, R6.4, R6.5, R6.6, R6.7_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/notification/SolarNotificationManager.kt`_

---

### Group 15 — ViewModels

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
