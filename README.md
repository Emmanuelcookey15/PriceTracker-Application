# Price Tracker Application

## Overview
Price Tracker Application is an Android app built with Kotlin and Jetpack Compose that displays a realtime stock feed and a symbol details screen. The app uses a shared local store as the single source of truth and drives live updates through a websocket-backed realtime session.

## Features
- Live feed of tracked stock symbols
- Price direction indicators
- Temporary row flash feedback for price increases and decreases
- Shared realtime session across feed and details
- Symbol details screen
- Deep link route: `stocks://symbol/{symbol}`
- Light and dark theme support

## Architecture
- Presentation: Compose screens, route composables, UI mappers, ViewModels
- Domain: repository interfaces and use cases
- Data:
  - Room local persistence
  - websocket transport with Ktor
  - realtime session runtime
  - simulation publisher for the current echo-socket backend

Key boundaries:
- `FeedViewModel` and `SymbolDetailsViewModel` focus on screen state mapping
- `RealtimeSessionViewModel` owns the shared UI-scoped realtime session lifecycle
- `QuoteRepositoryImpl` and `RealtimeSessionRepositoryImpl` implement the domain interfaces

## Stack
- Kotlin
- Jetpack Compose
- Navigation Compose
- Koin
- Ktor WebSockets
- Room
- Coroutines / Flow
- JUnit and Compose UI testing

## Project Structure
- `app/src/main/java/.../presentation`: screens, UI models, mappers, ViewModels
- `app/src/main/java/.../domain`: models, repository contracts, use cases
- `app/src/main/java/.../data`: local store, realtime runtime, transport, repository implementations
- `app/src/test`: unit tests
- `app/src/androidTest`: Compose UI and navigation tests

## Run
1. Open the project in Android Studio.
2. Sync Gradle.
3. Run the `app` configuration on an emulator or device.

## Test
- Unit tests:
  - `./gradlew testDebugUnitTest`
- Android UI test compile check:
  - `./gradlew compileDebugAndroidTestKotlin`
- Instrumented UI tests on a device/emulator:
  - `./gradlew connectedDebugAndroidTest`

## Deep Link
- Valid example:
  - `stocks://symbol/AAPL`

## Tradeoffs and Assumptions
- The current realtime backend path still uses an echo-socket simulation flow rather than a production market data backend.
- `RealtimeFeedConfig` and `RealtimeFeedPublisher` were introduced so endpoint, reconnect policy, and outbound feed behavior can be swapped without rewriting the session repository.
- The app currently optimizes for clean challenge submission architecture over backend completeness.

## Submission Notes
- Shared local state is the single source of truth for feed and details.
- The realtime session is scoped to shared UI state rather than process lifetime.
- Invalid blank-symbol deep links are handled safely with a non-crashing fallback state.
