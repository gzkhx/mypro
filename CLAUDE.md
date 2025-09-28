# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

MyPro is an Android application built with Kotlin and Jetpack Compose, following clean architecture principles with MVVM pattern. The app uses Dagger Hilt for dependency injection and includes features for media viewing, user authentication, and dynamic server configuration.

## Development Commands

### Build Commands
```bash
# Build the app
./gradlew build

# Build debug variant (points to dev API)
./gradlew assembleDebug

# Build release variant (points to prod API)  
./gradlew assembleRelease

# Clean build
./gradlew clean

# Install debug APK to device
./gradlew installDebug
```

### Testing Commands
```bash
# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest
```

## Architecture

### Clean Architecture Structure
- **Presentation Layer**: `presentation/ui/screen/` - Compose screens and ViewModels
- **Domain Layer**: `domain/` - Use cases, repository interfaces, domain models
- **Data Layer**: `data/` - Repository implementations, API services, Room database

### Key Architectural Patterns
- **MVVM**: ViewModels use StateFlow, Compose screens observe state
- **Repository Pattern**: Abstract interfaces in domain, implementations in data layer
- **Single Activity**: Navigation handled by Jetpack Navigation Compose
- **Dependency Injection**: Hilt modules in `di/` package

### Package Structure
```
com.gzk.mypro/
├── data/                   # Data layer (Room, Retrofit, repositories)
├── domain/                 # Domain layer (use cases, domain models)  
├── presentation/           # UI layer (Compose screens, ViewModels)
├── di/                     # Hilt dependency injection modules
├── config/                 # App configuration
└── utils/                  # Shared utilities
```

## Key Technologies

- **UI**: Jetpack Compose (BOM 2024.09.00)
- **DI**: Dagger Hilt 2.48
- **Network**: Retrofit 2.9.0 + OkHttp 4.12.0  
- **Database**: Room 2.6.1
- **Media**: Media3 ExoPlayer 1.4.1
- **Image Loading**: Coil 2.4.0
- **Logging**: Timber 5.0.1

## Build Configuration

- **Target/Compile SDK**: 35 (Android 14+)
- **Min SDK**: 26 (Android 8.0+)
- **Kotlin**: 2.0.21
- **AGP**: 8.9.0

### Build Variants
- **Debug**: Uses `https://api.dev.example.com/`, logging enabled
- **Release**: Uses `https://api.example.com/`, optimized build

## Development Notes

### State Management
- ViewModels expose `StateFlow` for UI state
- Use `NetworkResult` wrapper for API responses
- App configuration loaded dynamically at splash screen

### Database
- Room database with destructive migration fallback
- DAOs in `data/dao/`, entities in `data/local/entity/`

### Navigation
- Centralized navigation in `presentation/navigation/`
- Bottom navigation structure in HomeScreen

### Media Features
- ExoPlayer integration for video playback
- PhotoView for image viewing with zoom/pan capabilities
- Media viewer supports both images and videos

### Network Configuration  
- Base URL switching between debug/release builds
- 30-second timeouts for network operations
- HTTP logging interceptor in debug builds only

When working with this codebase, follow the existing clean architecture patterns and use Hilt for all dependency injection. The app uses modern Compose UI patterns with reactive state management.