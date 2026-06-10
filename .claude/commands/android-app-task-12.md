# Android App — Task 12: Create HamQSL DTO and XML remote source

Implement task 12 from the **android-app** specification.

## Context Files (read before implementing)
- `.claude/specs/android-app/requirements.md` — acceptance criteria
- `.claude/specs/android-app/design.md` — architecture and component interfaces
- `.claude/specs/android-app/tasks.md` — full task list and leverage references

## Group
Group 6 — Dashboard DTOs and Remote Sources

## Task Details
- [ ] 12. Create HamQSL DTO and XML remote source
  - Files: `app/src/main/kotlin/com/qrn/dashboard/data/remote/dto/HamQslDto.kt`, `app/src/main/kotlin/com/qrn/dashboard/data/remote/HamQslRemoteSource.kt`
  - `HamQslDto` — data class: `sfi: Int?`, `kIndex: Int?`, `aIndex: Int?`, `ssn: Int?`, `xrayClass: String?`
  - `HamQslRemoteSource.fetchSolarData(): HamQslDto` — OkHttp GET `https://www.hamqsl.com/solarxml.php`; parse response with `XmlPullParser` wrapped in `withContext(Dispatchers.IO)` (blocking parse must not run on caller dispatcher); map to `HamQslDto`; wrap all exceptions in `Result.failure` and rethrow as `IOException`
  - _Requirements: R1.1_

---

### Group 7 — Dashboard Repository Implementation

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
