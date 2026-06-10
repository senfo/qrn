# Android App — Task 24: Create SettingsRepositoryImpl

Implement task 24 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 11 — Settings Repository

## Task Details
- [ ] 24. Create SettingsRepositoryImpl
  - File: `app/src/main/kotlin/com/qrn/core/settings/SettingsRepositoryImpl.kt`
  - Implements `ISettingsRepository` using `DataStore<Preferences>`
  - Private `object PreferencesKeys` with all `Preferences.Key<T>` constants (REFRESH_INTERVAL_MINUTES, NOTIF_K_STORM, NOTIF_K_RECOVERY, NOTIF_SFI_JUMP, NOTIF_FLARE, THEME, LAST_NOTIF_* per event, NOTIF_PERMISSION_PROMPTED)
  - All `observe*` functions: `dataStore.data.map { prefs -> prefs[key] ?: default }.distinctUntilChanged()`
  - All `set*` functions: `dataStore.edit { prefs -> prefs[key] = value }`
  - _Requirements: R6, R7.2_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/settings/ISettingsRepository.kt`_

---

### Group 12 — Connectivity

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
