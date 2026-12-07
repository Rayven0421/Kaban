# Kaban 🪙

[![Android Min SDK](https://img.shields.io/badge/minSdk-26-blue.svg)](https://developer.android.com/about/versions/oreo/26)
[![Target SDK](https://img.shields.io/badge/targetSdk-35-orange.svg)](https://developer.android.com/about/versions/15)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.02.01-green.svg)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Custom%20Design-informational.svg)](https://m3.material.io)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

**Kaban** is a native Android offline-first personal budget manager built with Kotlin, Jetpack Compose, Room, and Hilt. It tracks income, expenses, and savings, compares spending with budgets, follows savings goals, and exports comprehensive reports — **100% offline with no account and no internet required**.

---

## 📋 Overview

Kaban empowers users to take full control of their personal finances without relying on cloud servers or third-party tracking. Designed around Clean Architecture and modern Android development best practices, Kaban provides lightning-fast financial insights, robust budgeting tools, and secure local data persistence.

---

## ✨ Features

### 1. Transactions & Categories
- Log income, expenses, and savings transfers with currency formatting and minor unit precision (`Long`).
- Attach custom notes, dates (`LocalDate`), and tags.
- Manage custom categories with configurable icons and color palettes.

### 2. Budgets & Pacing
- Set monthly or periodic budgets per category or overall.
- Real-time budget progress meters and automated pacing analysis (`On Track`, `Warning`, `Exceeded`).

### 3. Savings Goals
- Create and manage dedicated savings goals with target amounts and target dates.
- Track contributions and savings atomicity across transactions.

### 4. Interactive Dashboard & Charts
- Financial overview with balance hero cards, budget status cards, and recent transactions.
- Custom Jetpack Compose Canvas charts: **Spending Bar Chart** (daily trends) and **Category Donut Chart** (expense distribution).

### 5. History & Advanced Filtering
- Search and filter transaction history by date range, transaction type, and category using Paging 3.
- Quick cross-links and detail inspection panes.

### 6. Professional Reports Export
- Generate and export professional financial reports and summaries in multiple formats:
  - **PDF** (`PdfDocument`)
  - **Excel** (`.xlsx`)
  - **CSV**

### 7. Privacy & Offline First
- Zero cloud syncing and **no internet permission** requested in the manifest.
- Room database with exported schemas and safe migrations.

---

## 🛠️ Technology Stack

| Area | Technology / Library | Version |
|---|---|---|
| Language | Kotlin | `2.2.10` |
| UI Framework | Jetpack Compose (BOM) | `2026.02.01` |
| Design System | Material 3 (Custom Tokens) | — |
| Architecture | MVVM + Clean Architecture | — |
| DI | Dagger Hilt | `2.61` |
| Persistence | Room Database & DataStore Preferences | Room `2.6.1` / DataStore `1.1.3` |
| Async / Flow | Kotlin Coroutines & Flow | `1.10.1` |
| Navigation | Navigation Compose (Type-safe routes) | `2.8.8` |
| Lists | Paging 3 | `3.3.6` |
| Serialization | kotlinx.serialization | `1.8.0` |
| Testing | JUnit, Turbine, Coroutines Test, Room Testing | JUnit `4.13.2` / Turbine `1.2.0` |

---

## 🏛️ Architecture & Design

Kaban strictly follows **Clean Architecture** principles separating concerns into three primary layers:
1. **Domain (`domain/`)**: Pure Kotlin business logic containing use cases, domain models, calculators (`BalanceCalculator`, `BudgetCalculator`, `GoalCalculator`), validators, and repository interfaces. No Android framework dependencies.
2. **Data (`data/`)**: Concrete implementations of repositories, Room entities, DAOs, type converters, database callbacks, and report writers (`PdfReportWriter`, `XlsxReportWriter`, `CsvReportWriter`).
3. **Presentation / Feature (`feature/` & `core/`)**: Jetpack Compose screens, ViewModels with single `StateFlow` UI states, reusable design system components, and adaptive layout helpers (`rememberKabanLayout()`).

---

## 📁 Project Structure

```text
com.aetherbyte.kaban/
├── core/
│   ├── common/          # AppResult, AppError, Dispatchers, SnackbarController, UiText
│   ├── designsystem/    # Theme, colors, typography, shapes, spacing, and UI components
│   └── format/          # Date and number formatters
├── data/
│   ├── export/          # PDF, Excel, and CSV report export writers
│   ├── local/           # Room database, DAOs, entities, projections, converters, seeding
│   ├── mapper/          # Domain-Entity mappers
│   ├── preferences/     # DataStore preferences data source
│   └── repository/      # Repository implementations
├── di/                  # Hilt dependency injection modules (DatabaseModule, RepositoryModule)
├── domain/
│   ├── calc/            # Financial and budget calculation logic
│   ├── model/           # Domain data classes and enums
│   ├── repository/      # Repository contracts (interfaces)
│   ├── usecase/         # Use cases (ObserveDashboardUseCase, BuildReportUseCase)
│   └── validation/      # Input validators
├── feature/
│   ├── budgets/         # Budgets screen and editor
│   ├── categories/      # Categories screen and editor
│   ├── dashboard/       # Dashboard screen and summary cards
│   ├── onboarding/      # Onboarding flow
│   ├── reports/         # Reports screen and export options
│   ├── savings/         # Savings goals list, detail, and editor
│   └── transactions/    # History, filters, and transaction editor
└── navigation/          # KabanNavHost, scaffolds, and adaptive navigation chrome
```

---

## ⚙️ Requirements

- **Supported Platforms:** Android 8.0 (API level 26) to Android 15+ (API level 35).
- **Development Environment:** Android Studio (Current stable version with bundled JDK 11+ and Android SDK).

---

## 🚀 Installation & Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/Rayven0421/Kaban.git
   ```
2. Open the project folder in Android Studio.
3. Allow Gradle to sync dependencies automatically.
4. Connect an Android emulator or physical device (API 26+).

---

## 📦 Configuration

- **Local Properties (`local.properties`):** Optional release signing properties can be defined locally:
  ```properties
  kaban.keystore.path=path/to/keystore.jks
  kaban.keystore.password=your_store_password
  kaban.key.alias=your_key_alias
  kaban.key.password=your_key_password
  ```
  *(Note: Release signing keys are strictly local and ignored by git. A fresh clone builds successfully without any secret file).*

---

## 💻 Development & Build Commands

Build and verification tasks can be executed via Gradle (on Windows use `gradlew.bat`):

| Purpose | Gradle Command |
|---|---|
| **Quick Verification** (Rules + Tests + Lint + Debug Build) | `./gradlew verifyRules test lint assembleDebug` |
| **Architecture Rule Checks** | `./gradlew verifyRules` |
| **Unit Tests** | `./gradlew test` |
| **Lint Check** | `./gradlew lint` |
| **Debug APK Build** | `./gradlew assembleDebug` |
| **Release APK Build** | `./gradlew assembleRelease` |
| **Instrumented Android Tests** (Emulator running) | `./gradlew connectedDebugAndroidTest` |

---

## 🤖 Guide for Coding Agents & Developers

- **Money Rule:** Always use `Long` minor units for money. Never use `Float` or `Double`.
- **Date Rule:** Always use `LocalDate` with the injected `Clock`. Never use system time directly.
- **Error Handling:** Write operations return `AppResult`. Never swallow exceptions or leave empty catch blocks; display failures via `UiText`.
- **Layer Boundary:** Never import Room or DataStore into `feature/`. Never import Android classes into `domain/`.
- **State Flow:** Each ViewModel exposes a single UI state `StateFlow`.
- **Documentation Rules:** Keep architectural decisions and single sources of truth aligned with the codebase.

---

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.
