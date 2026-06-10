# Android App — Task 27: Create SolarNotificationManager

Implement task 27 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 14 — Notifications

## Task Details
- [ ] 27. Create SolarNotificationManager
  - File: `app/src/main/kotlin/com/qrn/core/notification/SolarNotificationManager.kt`
  - `fun createChannels(context: Context)` — creates `geomagnetic_storm` (IMPORTANCE_HIGH) and `propagation_update` (IMPORTANCE_DEFAULT) channels on API 26+
  - `suspend fun evaluate(previous: SolarReading?, current: SolarReading)`:
    1. Guard: `if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return`
    2. For each `NotificationEvent`: check toggle via `ISettingsRepository.observeNotificationEnabled(event).first()`
    3. Check deduplication: `now - settings.getLastNotificationTime(event) < 60.minutes && conditionUnchanged(previous, current, event)` → skip
    4. Evaluate threshold: K_STORM (current.kIndex ≥ 4), K_RECOVERY (previous?.kIndex ≥ 4 && current.kIndex ≤ 2), SFI_JUMP (current.sfi - (previous?.sfi ?: current.sfi) ≥ 15), FLARE (current.xrayClass in listOf(M, X))
    5. If threshold met: post `NotificationCompat.Builder` notification on the appropriate channel; `settings.setLastNotificationTime(event, now)`
  - _Requirements: R6.1, R6.2, R6.3, R6.4, R6.5, R6.7_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/settings/ISettingsRepository.kt`, `app/src/main/kotlin/com/qrn/dashboard/domain/model/SolarReading.kt`_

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
