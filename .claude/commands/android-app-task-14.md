# Android App — Task 14: Create SolarRepositoryImpl

Implement task 14 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 7 — Dashboard Repository Implementation

## Task Details
- [ ] 14. Create SolarRepositoryImpl
  - File: `app/src/main/kotlin/com/qrn/dashboard/data/repository/SolarRepositoryImpl.kt`
  - Implements `ISolarRepository`
  - `observeLatest()` — maps DAO Flow with `.map { it?.toDomain() }`
  - `observeHistory(days)` — computes `sinceMs`; maps DAO Flow
  - `refresh()`:
    - Launches `noaaSource.fetchSolarActivity()` and `hamQslSource.fetchSolarData()` concurrently via `async`
    - Merges: NOAA primary → `mergeInto` with HamQSL; if NOAA fails but HamQSL succeeds, use HamQSL alone; if both fail, `Result.failure`
    - On success: `dao.insert(reading.toEntity())`, `dao.deleteOlderThan(30 days ago)`
    - Returns `Result<SolarReading>`
  - _Requirements: R1.1, R1.2, R1.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/core/domain/repository/ISolarRepository.kt`, `app/src/main/kotlin/com/qrn/core/database/SolarReadingDao.kt`, `app/src/main/kotlin/com/qrn/dashboard/data/repository/SolarReadingMapper.kt`_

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
