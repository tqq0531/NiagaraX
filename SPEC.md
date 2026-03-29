# NiagaraX - Android Launcher App Specification

## 1. Project Overview

**Project Name:** NiagaraX
**Type:** Android Home Screen / Launcher Application

**Core Functionality:** A minimalist Android launcher inspired by Niagara Launcher, featuring a vertical app list on the left, customizable widgets on the right, and smooth gesture-based navigation.

## 2. Technology Stack & Choices

- **Language:** Kotlin 1.9.x
- **Min SDK:** 26 (Android 8.0)
- **Target SDK:** 34 (Android 14)
- **UI Framework:** Jetpack Compose with Material 3
- **Architecture:** MVVM with Clean Architecture
- **DI:** Hilt
- **State Management:** StateFlow + Compose State
- **Async:** Kotlin Coroutines + Flow
- **Key Libraries:**
  - Jetpack Compose BOM 2024.02.00
  - Glance (App Widget framework)
  - Hilt 2.50
  - Coil (image loading)
  - DataStore (preferences)

## 3. Feature List

### Core Features
1. **App Drawer** - Vertical scrolling list of all installed apps
2. **Home Screen** - Customizable home with widget areas
3. **Widget Support** - Add, remove, and resize home screen widgets
4. **App Search** - Quick search bar for finding apps
5. **Favorites** - Pin frequently used apps to top
6. **Gesture Navigation** - Swipe gestures for app launching and navigation
7. **Theme Support** - Light/Dark mode with custom accent colors
8. **Dock** - Bottom quick access dock for favorite apps

### System Integration
1. **Home Intent Handling** - Set as default home screen
2. **App Launching** - Launch apps via Intent
3. **Widget Provider** - Support for standard Android widgets
4. **Recent Apps** - Access to recent apps list

## 4. UI/UX Design Direction

### Overall Visual Style
- **Design Language:** Modern minimalist with Material 3 components
- **Philosophy:** Clean, distraction-free, focus on content
- **Animation:** Smooth transitions (200-300ms), subtle haptic feedback

### Color Scheme
- **Light Mode:**
  - Background: #FAFAFA (off-white)
  - Surface: #FFFFFF
  - Primary: #6750A4 (Material Purple)
  - On-Surface: #1C1B1F

- **Dark Mode:**
  - Background: #121212
  - Surface: #1E1E1E
  - Primary: #D0BCFF (Light Purple)
  - On-Surface: #E6E1E5

### Layout Approach
- **Two-Panel Layout (Tablet/Desktop):**
  - Left: Vertical app list (collapsible)
  - Right: Widget area

- **Single-Panel Layout (Phone - Default):**
  - Top: Search bar + minimal icon
  - Middle: Grid of widgets
  - Bottom: Vertical app list (horizontal scrollable rows by category)
  - Dock: 3-5 favorite apps at bottom

### Typography
- Font: System default (Roboto)
- App labels: 12-14sp
- Widget titles: 14-16sp
- Search: 16sp

### Iconography
- Adaptive icons (Material 3 style)
- Icon size: 48dp for apps, 64dp for dock
- Rounded corners: 12dp

## 5. Screen Structure

1. **HomeScreen** - Main screen with dock and widget area
2. **AllAppsScreen** - Full vertical list of installed apps
3. **WidgetPickerDialog** - Dialog to select widgets to add
4. **SettingsScreen** - Theme, gesture, and preference settings
5. **SearchOverlay** - Floating search UI overlay

## 6. Data Models

- `AppInfo` - App name, package, icon, category
- `WidgetInfo` - Widget id, type, position, size
- `UserPreferences` - Theme, dock apps, gesture settings

## 7. Permissions Required

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />
```
