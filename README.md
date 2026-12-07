# Kaban 🪙

[![Android Min SDK](https://img.shields.io/badge/minSdk-26-blue.svg)](https://developer.android.com/about/versions/oreo/26)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.02.01-green.svg)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Custom%20Design-orange.svg)](https://m3.material.io)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**Kaban** is a native Android, offline-first personal budget manager designed for privacy, speed, and reliability. It tracks income, expenses, and savings, compares spending against budgets with intelligent pacing indicators, manages savings goals, and exports comprehensive financial reports — **with no account and no internet required**.

---

## 🌟 Key Features

- **100% Offline & Private:** Zero cloud dependencies, no user accounts, and requires **no internet permission**. Your financial data never leaves your device.
- **Transaction & Category Management:** Log income and expenses with notes, custom categories, icons, and color-coded tags.
- **Budgeting with Pacing:** Set monthly or periodic budgets with real-time progress meters and spending pace analysis (On Track, Warning, Exceeded).
- **Savings Goals:** Create dedicated savings goals, track contributions, and watch your progress grow.
- **Interactive Visualizations:** Clean, custom Canvas-based charts including spending bar charts and category distribution donut charts.
- **Advanced History & Filtering:** Filter and search transactions with date ranges, categories, and transaction types.
- **Professional Reports Export:** Export your financial history and summaries to **PDF**, **Excel (`.xlsx`)**, and **CSV**.

---

## 🛠️ Tech Stack & Architecture

- **Language & UI:** Kotlin, Jetpack Compose, Material 3 with a custom design system.
- **Architecture:** MVVM (Model-View-ViewModel) with Clean Architecture layers (`domain`, `data`, `presentation`).
- **Persistence:** Room Database (with exported JSON schemas and robust type converters) and DataStore Preferences.
- **Dependency Injection & Async:** Hilt, Kotlin Coroutines, and `StateFlow`.
- **Navigation & Adaptive UI:** Navigation Compose with type-safe routes and responsive navigation chrome (floating navigation bar, navigation rail, and sidebar).

---

## 📁 Project Structure

```text
com.aetherbyte.kaban/
├── core/              # Design system, themes, formatting, custom charts, and common utilities
├── data/              # Room database, entities, DAOs, migrations, repositories, and export writers
├── di/                # Hilt modules (Database, Repository)
├── domain/            # Pure Kotlin business logic, domain models, validators, calculators, and use cases
├── feature/           # Feature screens, ViewModels, UI states, and modular components
└── navigation/        # Navigation host, top-level destinations, scaffold, and responsive chrome
```

---

## 🚀 Getting Started & Building

### Prerequisites
- **Android Studio** (Current stable version with bundled JDK and Android SDK).
- Android Device or Emulator running **API 26 (Oreo)** or higher.

### Building from Source
1. Clone the repository:
   ```bash
   git clone https://github.com/Rayven0421/Kaban.git
   ```
2. Open the project in Android Studio.
3. Sync project with Gradle files.
4. Run the app or build via command line:
   - **Debug Build:** `./gradlew assembleDebug` (Windows: `gradlew.bat assembleDebug`)
   - **Run Unit Tests:** `./gradlew test`
   - **Run Architecture Rules & Checks:** `./gradlew verifyRules`

---

## 🧪 Verification & Testing

Kaban includes a comprehensive test suite covering:
- **Unit Tests:** Domain validators, balance calculators, budget pacing, formatters, and ViewModels.
- **Room Instrumented Tests:** DAO queries, aggregates, and migration integrity tests using an in-memory test database.
- **Export Smoke Tests:** Verification of PDF, Excel, and CSV report generation.

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
