# My App

An app that aggregates solar data to predict the band conditions for amateur radio use.

## Tech Stack
- Language: Kotlin
- UI: Jetpack Compose
- Architecture: MVVM with Clean Architecture
- DI: Hilt
- Networking: Retrofit + OkHttp
- Local storage: Room
- Build: Gradle with Kotlin DSL

## SDK
- Min SDK: 26 (Android 8.0)
- Target SDK: 35

## Testing
- Unit tests for ViewModels and UseCases (JUnit5 + Mockk)
- No UI tests required for now

## Conventions
- One Composable per file
- Feature-based package structure (not layer-based)

## Constraints
- Don't add new dependencies without flagging it first
- Don't use deprecated Android APIs
