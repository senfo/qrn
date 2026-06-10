# Android App — Task 8: Write SolarReadingDao integration tests

Implement task 8 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 3 — Core Database

## Task Details
- [ ] 8. Write SolarReadingDao integration tests
  - File: `app/src/test/kotlin/com/qrn/core/database/SolarReadingDaoTest.kt`
  - In-memory Room database with `Room.inMemoryDatabaseBuilder`
  - Table-driven tests: insert + observeLatest, insert multiple + observeHistory range, getSecondLatest with 0/1/2+ rows, deleteOlderThan boundary
  - Use `kotlinx-coroutines-test` and `app.cash.turbine` to collect Flows
  - _Requirements: R1.2, R4.2, R5.1_

---

### Group 4 — Core Network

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
