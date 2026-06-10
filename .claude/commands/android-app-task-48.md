# Android App — Task 48: Create MainActivity

Implement task 48 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 20 — Entry Points

## Task Details
- [ ] 48. Create MainActivity
  - File: `app/src/main/kotlin/com/qrn/MainActivity.kt`
  - `@AndroidEntryPoint class MainActivity : ComponentActivity()`
  - `onCreate`: `WindowCompat.setDecorFitsSystemWindows(window, false)` for edge-to-edge; `setContent { QrnApp() }`
  - First-launch notification permission (API ≥ 33): check `ISettingsRepository.isNotificationPermissionPrompted()`; if false, launch `ActivityResultContracts.RequestPermission(POST_NOTIFICATIONS)` then call `markNotificationPermissionPrompted()`
  - `QrnApp` composable: observes `SettingsViewModel.theme`, wraps `QrnNavHost` in `MaterialTheme` with `dynamicDarkColorScheme` / `dynamicLightColorScheme` / `systemColorScheme` per theme setting
  - _Requirements: R6.6, R7.4_
  - _Leverage: `app/src/main/kotlin/com/qrn/navigation/QrnNavHost.kt`_

---

### Group 21 — Use Case Unit Tests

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
