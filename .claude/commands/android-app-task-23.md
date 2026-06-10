# Android App — Task 23: Create ISettingsRepository interface

Implement task 23 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 11 — Settings Repository

## Task Details
- [ ] 23. Create ISettingsRepository interface
  - File: `app/src/main/kotlin/com/qrn/core/settings/ISettingsRepository.kt`
  - Define `RefreshInterval` sealed class: `MIN_15, MIN_30, MIN_60, MANUAL`; each with `val minutes: Int` (-1 for MANUAL)
  - Define `AppTheme` enum: `SYSTEM, LIGHT, DARK`
  - Define `NotificationEvent` enum: `K_STORM, K_RECOVERY, SFI_JUMP, FLARE`
  - Interface methods (all suspend or Flow as appropriate per design.md)
  - _Requirements: R6, R7_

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
