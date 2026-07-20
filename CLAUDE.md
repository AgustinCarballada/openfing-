# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

```bash
# Desktop (JVM) — hot reload
./gradlew :desktopApp:hotRun --auto

# Desktop — standard run
./gradlew :desktopApp:run

# Web — Wasm target (faster, modern browsers)
./gradlew :webApp:wasmJsBrowserDevelopmentRun

# Web — JS target (older browsers)
./gradlew :webApp:jsBrowserDevelopmentRun

# Build all modules
./gradlew build

# Clean all
./gradlew clean

# Run tests (none written yet — test sources go in shared/src/commonTest/)
./gradlew test
```

## Project Overview

**openFing+** — A Kotlin Multiplatform (KMP) student productivity dashboard built with **Compose Multiplatform 1.11.1** and **Material 3**. Targets:

- **Desktop (JVM)** via `:desktopApp` module (undecorated transparent 1200x800 window with custom title bar)
- **Web (JS + Wasm)** via `:webApp` module

All shared UI and business logic live in the `:shared` KMP module. Data is currently hardcoded — there is no API client or database layer yet.

## Architecture & Module Layout

```
openfing_plus/
├── shared/                          # KMP module (JVM "desktop" target)
│   └── src/commonMain/kotlin/me/ragus/openfing_plus/
│       ├── App.kt                   # Root composable — Screen enum + navigation + custom window chrome
│       ├── Platform.kt              # expect declarations (device type detection)
│       └── ui/
│           ├── theme/               # Color.kt + Theme.kt — custom Material3 light scheme
│           ├── components/          # Reusable composables (Sidebar, custom buttons)
│           └── screens/
│               ├── dashboard/       # Welcome view, course cards, task stats
│               ├── calendar/        # Monthly grid with event dot indicators
│               ├── kanban/          # 3-column board (pending/in progress/completed)
│               ├── easyfing/        # Notes & folders grid with search
│               └── pomodoro/        # Timer with circular countdown, LaunchedEffect-based
├── desktopApp/                      # Desktop entry — application { Window(...) { App() } }
│   └── src/jvmMain/kotlin/me/ragus/openfing_plus/Main.kt
└── webApp/                          # Web entry — ComposeViewport { App() }
    └── src/webMain/kotlin/me/ragus/openfing_plus/main.kt
```

### Key patterns

- **Navigation**: `Screen` enum (Dashboard, Calendar, Kanban, Easyfing, Pomodoro) driven by `remember { mutableStateOf }` in `App.kt`. No navigation library.
- **State management**: Local `remember`/`mutableStateOf` per screen. `androidx-lifecycle-viewmodel-compose` is declared in the version catalog but not yet used.
- **Theme**: Single `lightColorScheme` with blue primary (`#2968FB`) and red tertiary (`#D9534F`). No dark theme yet.
- **Platform**: `expect fun getPlatform(): Platform` with `actual` implementations in `desktopMain`, `jsMain`, `wasmJsMain`.
- **UI language**: Spanish (UI labels, descriptions).

## Dependencies

| Purpose | Coordinates |
|---------|-------------|
| KMP + Compose | Kotlin 2.4.10, Compose Multiplatform 1.11.1 |
| UI | Compose runtime, foundation, material3 (1.11.0-alpha07), ui, materialIconsExtended |
| Resources | `compose.components.resources` |
| Testing | `kotlin-test`, `kotlin-test-junit`, `junit` (declared, no tests written) |

Toolchain: **Gradle 9.1.0** (wrapper), **JDK 21** (via `foojay-resolver-convention`). Build cache and configuration cache both enabled.

## Gradle Conventions

- Version catalog: `gradle/libs.versions.toml` for all dependency/plugin versions
- Plugin versions are **not** repeated in subproject `build.gradle.kts` — they use `alias(libs.plugins.*)` or the `compose.*` accessor
- `:shared/build.gradle.kts` uses the `compose.runtime`, `compose.foundation` etc. accessors (not `libs.*`)
- `:desktopApp` uses `compose.desktop.currentOs` and `compose.desktop.application { ... }` for packaging (DMG/MSI/DEB, package name "StudentMoodleApp")
