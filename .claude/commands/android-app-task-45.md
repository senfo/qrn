# Android App — Task 45: Create SettingsScreen

Implement task 45 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 18 — UI Composables

## Task Details
- [ ] 45. Create SettingsScreen
  - File: `app/src/main/kotlin/com/qrn/settings/presentation/ui/SettingsScreen.kt`
  - `@Composable fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel())`
  - Three sections via `Column`: Refresh Interval (RadioGroup of 4 options), Notifications (one `Switch` per `NotificationEvent`), Theme (RadioGroup of 3 options)
  - Each control calls the appropriate `viewModel.set*()` on change; all interactive elements `Modifier.heightIn(min = 48.dp)`
  - Show notification permission rationale `Text` + `Button("Open Settings")` when `!NotificationManagerCompat.from(context).areNotificationsEnabled()` and the user has dismissed the system prompt
  - _Requirements: R7.1, R7.2, R7.4_

---

### Group 19 — Navigation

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
