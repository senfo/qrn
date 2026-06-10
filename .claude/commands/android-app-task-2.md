# Android App — Task 2: Configure AndroidManifest.xml

Implement task 2 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 1 — Project Scaffolding

## Task Details
- [ ] 2. Configure AndroidManifest.xml
  - File: `app/src/main/AndroidManifest.xml`
  - Add `INTERNET` and `POST_NOTIFICATIONS` permissions
  - Declare `MainActivity` with `android:exported="true"` and edge-to-edge theme
  - Declare `QrnApplication` as the application class
  - Note: WorkManager handles its own boot scheduling internally; no `RECEIVE_BOOT_COMPLETED` permission or custom BroadcastReceiver needed
  - _Requirements: R1.1, R6_

---

### Group 2 — Core Domain Models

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
