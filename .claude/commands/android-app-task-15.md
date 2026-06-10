# Android App — Task 15: Write SolarRepositoryImpl unit tests

Implement task 15 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 7 — Dashboard Repository Implementation

## Task Details
- [ ] 15. Write SolarRepositoryImpl unit tests
  - File: `app/src/test/kotlin/com/qrn/dashboard/data/repository/SolarRepositoryImplTest.kt`
  - Mockk fakes for `NoaaRemoteSource`, `HamQslRemoteSource`, `SolarReadingDao`
  - Test cases: both sources succeed (merge sets `source = MERGED`, `ssn` from HamQSL), NOAA fails + HamQSL succeeds (source = HAMQSL), both fail returns `Result.failure`, DAO `insert` called on success, `deleteOlderThan` called after insert, NOAA succeeds + HamQSL fails (source = NOAA, `ssn` defaults to 0)
  - _Requirements: R1.1, R1.2, R1.3_
  - _Leverage: `app/src/main/kotlin/com/qrn/dashboard/data/repository/SolarRepositoryImpl.kt`_

---

### Group 8 — Band Condition Engine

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
