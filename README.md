# NiagaraX

> A minimalist Android launcher inspired by Niagara Launcher, built with Jetpack Compose.
> This is just the initial version and there are still many bugs. If you are a developer, you are welcome to participate.

![Platform](https://img.shields.io/badge/platform-Android-green)
![Language](https://img.shields.io/badge/language-Kotlin-blue)
![Min SDK](https://img.shields.io/badge/Min%20SDK-26%20(Android%208.0)-orange)
![Target SDK](https://img.shields.io/badge/Target%20SDK-34%20(Android%2014)-orange)

## Features

- **Minimalist Design** - Clean, distraction-free interface with vertical app list
- **App Search** - Quick search for installed applications
- **Favorites Dock** - Bottom dock for frequently used apps
- **Widget Support** - Add, remove, and resize home screen widgets
- **Theme Support** - Light/Dark mode with custom accent colors
- **Gesture Navigation** - Smooth gesture-based interactions

## Screenshots

<img width="592" height="1244" alt="image" src="https://github.com/user-attachments/assets/d1a548d5-aab5-4005-9bdc-0bdd72a8ab3b" />
<img width="628" height="1294" alt="image" src="https://github.com/user-attachments/assets/fc5a86df-fc00-4e24-9975-8d0f138f2bab" />
<img width="630" height="1266" alt="image" src="https://github.com/user-attachments/assets/07386b6a-1063-44a6-a503-a04f900728c0" />
<img width="618" height="1290" alt="image" src="https://github.com/user-attachments/assets/cea2352a-8c8a-44ed-9201-a5ee210480bd" />


## Tech Stack

| Technology | Description |
|------------|-------------|
| Kotlin 1.9.x | Programming language |
| Jetpack Compose | Modern UI toolkit |
| Material 3 | Design system |
| Hilt | Dependency injection |
| Coil | Image loading |
| DataStore | Preferences storage |
| Glance | App Widget framework |

## Architecture

Built with **MVVM** architecture pattern and **Clean Architecture** principles:

- **UI Layer** - Jetpack Compose screens and components
- **Domain Layer** - Business logic and use cases
- **Data Layer** - Repositories and data sources

## Getting Started

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK with API 34

### Build

```bash
./gradlew assembleDebug
```

### Install

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## Project Structure

```
app/src/main/java/com/niagarax/app/
├── di/                    # Hilt modules
├── data/                  # Data layer
│   ├── model/             # Data models
│   ├── repository/        # Repository implementations
│   └── source/            # Data sources
├── domain/                # Domain layer
│   ├── model/             # Domain models
│   ├── repository/        # Repository interfaces
│   └── usecase/           # Use cases
└── ui/                    # UI layer
    ├── components/        # Reusable Compose components
    ├── screen/            # App screens
    ├── theme/             # Material 3 theming
    └── widget/            # Glance widgets
```

## Disclaimer

NiagaraX is an open-source project inspired by [Niagara Launcher](https://niagaralauncher.app/). This project is for educational and personal learning purposes only. Please support the original developers by purchasing Niagara Launcher if you find it useful.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
