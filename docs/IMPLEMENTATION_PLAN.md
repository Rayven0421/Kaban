# IMPLEMENTATION_PLAN.md — Kaban Implementation Guide

**Status:** The main guide for the implementing agent (Gemini in Android Studio). It explains **what to build, in what order, and how to verify it**. Step-by-step work items are in `TASKS.md`; this file gives the context those tasks rely on.
**Related:** `ARCHITECTURE.md` (class names), `DATABASE.md`, `DESIGN_SYSTEM.md`, `NAVIGATION.md`, `FEATURES.md`, `TESTING.md`, `ROADMAP.md`.

---

## 1. How to use this plan

1. Read `AGENTS.md`, then `README.md` (documentation index), then this file.
2. Work through `TASKS.md` **one task at a time, in order**. A task is the unit of work; a phase is a group of tasks.
3. Before each task, read the documents the task references and inspect the **actual project files** (do not assume).
4. After each task: build, run the task's verification commands, report modified files and results (`GEMINI.md`).
5. At the end of a phase, run the **phase gate** (§8) before starting the next phase.
6. If a document is ambiguous or contradicts another, **stop and ask**; do not guess.

Roles: **Human** = the project owner (does the manual steps marked “HUMAN”). **Agent** = the coding agent.

---

## 2. Required project setup

### 2.1 Manual steps (HUMAN, before the first agent task)

| # | Step |
|---|---|
| H-1 | Install the **current stable Android Studio** with its bundled JDK and an Android SDK. Create at least one phone emulator (e.g., Pixel 6, API 34+) and one tablet emulator (e.g., Pixel Tablet). Also enable the **resizable emulator** if available |
| H-2 | Create a **new project**: template “Empty Activity” (Jetpack Compose), name **Kaban**, package **`com.aetherbyte.kaban`**, language Kotlin, build configuration **Kotlin DSL**, minimum SDK **API 26**. Leave compile/target SDK at the template default |
| H-3 | Copy the 13 documentation files into the project exactly as placed in this package: `README.md`, `AGENTS.md`, `GEMINI.md` in the project root and the other ten in `docs/` |
| H-4 | `git init`; add a `.gitignore` (Android Studio’s default plus `local.properties`, `*.jks`, `*.keystore`, `/app/release`); make the first commit |
| H-5 | Download the fonts (**Bricolage Grotesque** Medium/SemiBold/Bold and **Instrument Sans** Regular/Medium/SemiBold, static `.ttf`, OFL licence) from Google Fonts and keep them ready for task P1-T04 (file names in `DESIGN_SYSTEM.md` §4) |
| H-6 | Make sure the Gradle sync of the untouched template succeeds, and note the exact Kotlin, AGP and Gradle versions Android Studio generated (they go into `docs/PROGRESS.md`) |

### 2.2 Dependency policy

* **All versions live only in `gradle/libs.versions.toml`.** Do not invent version numbers. Use the versions Android Studio suggests, or read them from the official release notes pages. Keep Kotlin, KSP, Compose, Hilt and Room **mutually compatible**; the KSP version must be the one documented as compatible with the project's Kotlin version. If a sync fails because of version incompatibility, **stop and report** the exact error.
* **Allowed libraries** (nothing else without a task that names it):

| Area | Library |
|---|---|
| Core | `androidx.core:core-ktx`, `androidx.core:core-splashscreen`, `androidx.activity:activity-compose` |
| Lifecycle | `lifecycle-runtime-ktx`, `lifecycle-runtime-compose`, `lifecycle-viewmodel-compose` |
| Compose | Compose BOM; `ui`, `ui-graphics`, `ui-tooling-preview`, `material3`, `material-icons-extended`; debug: `ui-tooling`, `ui-test-manifest` |
| Navigation | `androidx.navigation:navigation-compose` |
| DI | `hilt-android`, `hilt-compiler` (KSP), `androidx.hilt:hilt-navigation-compose` |
| Persistence | `room-runtime`, `room-ktx`, `room-compiler` (KSP), `room-paging` |
| Paging | `androidx.paging:paging-compose` (and `paging-common` through Room Paging) |
| Preferences | `androidx.datastore:datastore-preferences` |
| Serialization | `kotlinx-serialization-json` (+ the Kotlin serialization Gradle plugin) |
| Coroutines | `kotlinx-coroutines-android` |
| Unit tests | `junit:junit` (4), `kotlinx-coroutines-test`, `app.cash.turbine:turbine` |
| Instrumented tests | `androidx.test.ext:junit`, `androidx.test:runner`, `androidx.test:core`, `androidx.compose.ui:ui-test-junit4`, `androidx.room:room-testing` |

* **Forbidden:** Firebase (any), Retrofit/OkHttp/Ktor, Coil, Apache POI, SQLCipher, Timber, any analytics/ads SDK, LiveData, RxJava, Koin/Dagger-without-Hilt, Vico or any chart library, Accompanist.

### 2.3 Gradle and manifest expectations

| Item | Requirement |
|---|---|
| `minSdk` | 26 |
| Build types | `debug` and `release` **only** (no custom types). `release`: minify and shrink resources **on**, default ProGuard file plus `proguard-rules.pro` containing only comments (add a keep rule **only** if a crash proves it necessary) |
| Release signing | Read `kaban.keystore.path`, `kaban.keystore.password`, `kaban.key.alias`, `kaban.key.password` from `local.properties`. If absent, the release build is **unsigned**. **No fallback literal anywhere** |
| Room schemas | KSP argument `room.schemaLocation = "$projectDir/schemas"`; add `app/schemas` as an `androidTest` assets source directory |
| Unit-test options | `testOptions.unitTests.isReturnDefaultValues = true` (so `Log.e` does not crash JVM tests) |
| Plugins | Android application, Kotlin Android, Kotlin Compose, KSP, Hilt, Kotlin serialization; `buildFeatures { compose = true; buildConfig = true }` |
| Manifest | `android:name=".KabanApp"`; **no `INTERNET` permission**; `android:resizeableActivity="true"`; no `screenOrientation`; `windowSoftInputMode="adjustResize"`; `android:allowBackup="true"` with `android:dataExtractionRules="@xml/data_extraction_rules"` and `android:fullBackupContent="@xml/backup_rules"` (files created in P11-T05; until then use `allowBackup="false"`, then switch); `<layout android:minWidth="320dp" android:minHeight="320dp"/>` inside `<activity>` |
| Edge-to-edge | `enableEdgeToEdge()` in `MainActivity`; every screen applies window insets (system bars and IME) |
| Source layout | Exactly the tree in §2.4 |

### 2.4 Target project structure

```
Kaban/
├── README.md  AGENTS.md  GEMINI.md
├── docs/  (PROJECT_OVERVIEW, IMPLEMENTATION_PLAN, ARCHITECTURE, DESIGN_SYSTEM, DATABASE,
│           NAVIGATION, FEATURES, TESTING, ROADMAP, TASKS) + PROGRESS.md + DECISIONS.md (created in P1-T01)
├── gradle/libs.versions.toml
├── build.gradle.kts  settings.gradle.kts  gradle.properties
└── app/
    ├── build.gradle.kts  proguard-rules.pro
    ├── schemas/                                  (Room schema JSON, committed)
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/aetherbyte/kaban/
        │   │   ├── KabanApp.kt  MainActivity.kt
        │   │   ├── navigation/      Route.kt TopLevelDestination.kt KabanNavHost.kt KabanScaffold.kt
        │   │   │                    KabanFloatingNavBar.kt KabanNavigationRail.kt KabanSidebar.kt
        │   │   │                    ContentContainer.kt PlaceholderScreen.kt
        │   │   ├── core/
        │   │   │   ├── common/      AppResult.kt AppError.kt SafeCall.kt UiText.kt UiState.kt ErrorMapping.kt
        │   │   │   │                FeatureFlags.kt SnackbarController.kt Dispatchers.kt
        │   │   │   ├── format/      DateFormatter.kt
        │   │   │   └── designsystem/
        │   │   │       ├── theme/       Color.kt Type.kt Shape.kt Spacing.kt Theme.kt
        │   │   │       ├── adaptive/    KabanLayout.kt LayoutRules.kt
        │   │   │       ├── components/  Buttons.kt Cards.kt Inputs.kt Categories.kt Dialogs.kt Transactions.kt
        │   │   │       │                BudgetMeter.kt States.kt TopBar.kt
        │   │   │       ├── charts/      BarChart.kt DonutChart.kt ChartMath.kt
        │   │   │       └── UiTextExt.kt
        │   │   ├── domain/
        │   │   │   ├── model/       (enums and data classes of ARCHITECTURE §5)
        │   │   │   ├── money/       CurrencyInfo.kt SupportedCurrencies.kt MoneyParser.kt MoneyFormatter.kt
        │   │   │   ├── validation/  ValidationLimits.kt TransactionValidator.kt CategoryValidator.kt
        │   │   │   │                BudgetValidator.kt GoalValidator.kt
        │   │   │   ├── calc/        BalanceCalculator.kt PeriodResolver.kt BudgetCalculator.kt GoalCalculator.kt
        │   │   │   ├── repository/  (7 interfaces)
        │   │   │   └── usecase/     ObserveDashboardUseCase.kt BuildReportUseCase.kt
        │   │   ├── data/
        │   │   │   ├── local/       KabanDatabase.kt Converters.kt DatabaseCallback.kt DefaultCategories.kt
        │   │   │   │                entity/ dao/ projection/
        │   │   │   ├── mapper/  preferences/  repository/  export/  backup/
        │   │   ├── di/              AppModule.kt DatabaseModule.kt PreferencesModule.kt RepositoryModule.kt
        │   │   └── feature/         onboarding/ dashboard/ transactions/(editor/) budgets/(editor/) savings/(detail/ editor/)
        │   │                        categories/(editor/) reports/ settings/ backup/ more/ main/
        │   └── res/                 values/strings.xml  values/themes.xml  font/  xml/  drawable/ mipmap-*/
        ├── test/java/com/aetherbyte/kaban/ (mirrors main; fakes/)
        └── androidTest/java/com/aetherbyte/kaban/
```

### 2.5 The `verifyRules` Gradle task (created in P1-T10)

Register `tasks.register("verifyRules")` in `app/build.gradle.kts`. It scans files and **fails the build (throws `GradleException`) listing `file:line`** for every violation. It must run on Windows, macOS and Linux (pure Kotlin/Java file IO, no shell). Rules:

| Id | Scope | Pattern that must **not** appear |
|---|---|---|
| VR-1 | `app/src/**` | `fallbackToDestructiveMigration` |
| VR-2 | `src/main` | `GlobalScope` |
| VR-3 | `src/main` | `LiveData` (any occurrence) |
| VR-4 | `src/main` | an empty catch block: regex `catch\s*\([^)]*\)\s*\{\s*\}` |
| VR-5 | `src/main/**/domain/**` | `import android.` or `import androidx.` — **except** lines starting `import androidx.paging.` |
| VR-6 | `src/main` outside `/data/` and `/di/` | `import androidx.room` |
| VR-7 | `src/main` except `core/designsystem/theme/Color.kt`, `core/designsystem/components/Categories.kt`, `data/local/DefaultCategories.kt` | colour hex literals: regex `0x[0-9A-Fa-f]{6,8}` |
| VR-8 | `src/main/**/domain/**`, `src/main/**/data/**` | `Minor[A-Za-z]*\s*:\s*(Double|Float)` (money as floating point) |
| VR-9 | `src/main/**/domain/**`, `src/main/**/data/**` | `LocalDate.now()` with empty parentheses, `System.currentTimeMillis`, `Instant.now()` with empty parentheses, `LocalDateTime.now()` |
| VR-10 | `src/main/**/feature/**`, `src/main/**/core/designsystem/**` (excluding files ending `Previews.kt`) | hard-coded UI text: regex `Text\(\s*"`, `text\s*=\s*"`, `contentDescription\s*=\s*"` |
| VR-11 | `src/main` | network/Firebase use: `java.net.`, `okhttp`, `retrofit`, `firebase`, `HttpURLConnection` |
| VR-12 | `src/main/**/feature/**` | raw breakpoints: regex `screenWidthDp`, `(widthDp|maxWidth)\s*[<>]=?\s*[0-9]` |
| VR-13 | `src/main/AndroidManifest.xml` | `android.permission.INTERNET` |
| VR-14 | `src/main` | `@file:Suppress` or `@Suppress` with the word `unused` (do not hide warnings) |

Each rule prints its id. If a rule has a legitimate exception, change **this table and the task**, not the rule silently.

---

## 3. Development sequence and dependencies

```mermaid
flowchart LR
    P1[P1 Foundation + design system] --> P2[P2 Navigation + adaptive UI]
    P1 --> P3[P3 Domain + Room + repositories]
    P2 --> P4[P4 Transactions, categories, onboarding]
    P3 --> P4
    P4 --> P5[P5 Dashboard]
    P5 --> P6[P6 Budgets]
    P4 --> P7[P7 Savings]
    P5 --> P7
    P6 --> P5b[Dashboard budget card wired in P6]
    P7 --> P8[P8 History + filtering]
    P6 --> P8
    P8 --> P9[P9 Export]
    P9 --> P11[P11 Reliability + backup]
    P11 --> P13[P13 Release]
    P11 -.optional, owner approval.-> P10[P10 Journal]
    P11 -.post-MVP.-> P12[P12 Cloud - not scheduled]
```

| Feature | Needs (earlier) | Why |
|---|---|---|
| F-00 shell | P1 theme, components | Chrome uses tokens and icons |
| F-03 transactions | P3 repositories, P2 editor host | Editor writes through `TransactionRepository` |
| F-02 dashboard | P3 queries, P4 data entry | Needs data to show |
| F-05 budgets | P3 `BudgetRepository`, P5 dashboard (card) | Meter component from P1 |
| F-06 savings | P3, P4 editor (savings types) | Deposits/withdrawals use the transaction editor |
| F-07 history | P4 rows/editor, P3 paging | Replaces the simple list from P4 |
| F-08 reports | P5 queries, P8 rows | Same queries as the dashboard |
| F-10 backup | P3 DAOs, all entities finished | Backs up everything |

---

## 4. Conventions the agent must follow

| Topic | Convention |
|---|---|
| Strings | Key naming `<area>_<element>_<purpose>`, e.g. `dashboard_title`, `editor_save`, `validation_amount_required`. All in `res/values/strings.xml`. Default category names `category_default_food`, … (one per seeded category) |
| Test tags | `nav_home`, `nav_transactions`, `nav_budgets`, `nav_savings`, `nav_more`, `nav_add`, plus `<screen>_<element>` such as `editor_amount`, `editor_save`, `dashboard_side_column` |
| Composable files | One screen or one component group per file; a file stays under about 300 lines; split by responsibility |
| Previews | `XPreviews.kt` per feature with Compact (360×800), Medium (700×900), Expanded (1280×800), landscape (800×360) |
| Commits | One commit per task, message `P4-T05: Transaction editor screen` |
| Naming | Packages lowercase; classes as in `ARCHITECTURE.md`; `onXxx` for user-action functions; `observeXxx` for Flow-returning repository functions |
| Time | Always inject `Clock`; never call `now()` without it |
| Logging | `Log.e(TAG, message, throwable)` in `safeCall` only; no logging of amounts or descriptions |

---

## 5. Phase-by-phase implementation guide

Each phase lists the **required classes and responsibilities** (names from the catalogues), **exact expectations**, **expected outputs** and **verification**.

### Phase 1 — Foundation and design system (tasks P1-T01…P1-T10)
* **Classes:** `KabanApp`, `MainActivity` (minimal), `AppResult`, `AppError`, `ValidationIssue`, `ConflictReason`, `ValidationField`, `ValidationError`, `SafeCall`, `UiText`, `UiState`, `ErrorMapping`, `FeatureFlags`, `SnackbarController`, `SnackbarMessage`, `Dispatchers`; `CurrencyInfo`, `SupportedCurrencies`, `MoneyParser`, `MoneyFormatter`; theme (`Color`, `Type`, `Shape`, `Spacing`, `Theme`); components `AmountText`, `SummaryCard`, `KabanCard`, `EmptyState`, `ErrorState`, `ShimmerBox`, `SectionHeader`, `BudgetMeter`, buttons.
* **Expectations:** colours exactly as `DESIGN_SYSTEM.md` §3; fonts bundled; money parsing exactly as `FEATURES.md` F-03; `verifyRules` enforcing §2.5.
* **Outputs:** buildable project; unit tests for money; previews of every component in light and dark.
* **Verification:** `./gradlew verifyRules test lint assembleDebug` all pass from a clean checkout with no git-ignored file present; contrast values recorded in `PROGRESS.md`.

### Phase 2 — Navigation and adaptive UI (P2-T01…P2-T08)
* **Classes:** `KabanLayout`, `LayoutRules`, `LocalKabanLayoutOverride`, `rememberKabanLayout`, `Route`, `TopLevelDestination`, chrome components, `KabanScaffold`, `ContentContainer`, `KabanNavHost`, `PlaceholderScreen`, `KabanTopBar`, `LocalOnOpenMore`, `EditorContainer`, `PreferencesDataSource`, `PreferencesRepository(+Impl)`, `UserPreferences`, `ThemeMode`, `MainViewModel`, `MoreScreen`, `SettingsScreen`, `AboutScreen`.
* **Expectations:** `NAVIGATION.md` §1 and §6; chrome selection exactly per `DESIGN_SYSTEM.md` §11.1; onboarding is shown outside the NavHost (a placeholder `OnboardingScreen` until P4).
* **Outputs:** an app that launches, switches tabs, adapts to window size, persists the theme.
* **Verification:** `LayoutRules` unit tests; navigation tests of `TESTING.md` §7; manual resize on the resizable emulator.

### Phase 3 — Domain, database and repositories (P3-T01…P3-T12)
* **Classes:** all domain models/enums; validators; calculators; `PeriodResolver`; entities, DAOs, projections, `KabanDatabase`, `Converters`, `DatabaseCallback`, `DefaultCategories`; mappers; repository interfaces and implementations for categories, transactions, budgets, savings; `RepositoryModule`, `DatabaseModule`, `AppModule`; fakes and fixtures.
* **Expectations:** `DATABASE.md` in full — SQL as written, INV and CALC ids; INV-06 inside `database.withTransaction`; the History query and summary share one WHERE clause.
* **Outputs:** `app/schemas/.../1.json`; DAO and repository tests passing on an emulator.
* **Verification:** `TESTING.md` §3 and §6 tests pass and are **run** with `connectedDebugAndroidTest`, results recorded.

### Phase 4 — Transactions, categories, onboarding (P4-T01…P4-T10)
* **Classes:** `MoneyField`, `DateField`, `SegmentedTypeSelector`, `CategoryChip`, `CategoryPicker`, `CategoryIcon`, `IconKeys`, `ColorPalette`, `ConfirmDialog`, `TransactionRow`, `DayHeader`, `CategoriesScreen/ViewModel/UiState`, `CategoryEditor*`, `TransactionEditor*`, a **temporary** simple `TransactionsScreen` (replaced in P8), `OnboardingScreen/ViewModel/UiState`.
* **Expectations:** `FEATURES.md` F-01, F-03, F-04; Add action wired from the chrome; undo via `SnackbarController`.
* **Outputs:** data entry works end to end; categories manageable; onboarding done.
* **Verification:** AC-01-x, AC-03-x, AC-04-x; ViewModel tests of `TESTING.md` §5; manual check on emulator.

### Phase 5 — Dashboard (P5-T01…P5-T07)
* **Classes:** `ChartMath`, `BarChart`, `DonutChart`, `ObserveDashboardUseCase`, `DashboardScreen/ViewModel/UiState`, `BalanceHeroCard`, `RecentTransactionsCard`, `SpendingBarChartCard`, `CategoryDonutCard`, `BudgetOverviewCard`, `InsightRow`, `MonthStepper`.
* **Expectations:** `FEATURES.md` F-02 and layouts in `DESIGN_SYSTEM.md` §11.4. Budget parts render their empty prompt until P6.
* **Verification:** AC-02-x with the fixture (the budget figures are verified after P6); previews at 3 widths.

### Phase 6 — Budgets (P6-T01…P6-T07)
* **Classes:** `BudgetsScreen/ViewModel/UiState`, `BudgetCard`, `BudgetEditorScreen/ViewModel/UiState`; dashboard `BudgetOverviewCard` wired to real data.
* **Expectations:** `FEATURES.md` F-05; versioned edits via `changeMonthlyAmount`.
* **Verification:** AC-05-x; fixture numbers on screen; budget tests in `TESTING.md` §3.5 and §6.

### Phase 7 — Savings (P7-T01…P7-T05)
* **Classes:** `SavingsScreen/ViewModel/UiState`, `GoalCard`, `GoalDetail*`, `GoalEditor*`.
* **Expectations:** `FEATURES.md` F-06; deposits/withdrawals use `TransactionEditor` with `type` and `goalId`.
* **Verification:** AC-06-x; atomicity tests of `TESTING.md` §6.

### Phase 8 — History and filtering (P8-T01…P8-T07)
* **Classes:** `TransactionsScreen` (real), `TransactionsViewModel`, `TransactionsUiState`, `HistoryFilterState`, `HistoryListItem`, `FilterPanel`, `TransactionDetailPane`.
* **Expectations:** `FEATURES.md` F-07; Paging 3; the summary header from `observeHistorySummary`; no day totals; two-pane at Expanded.
* **Verification:** AC-07-x; performance check of `TESTING.md` §12.1 after P11-T06 provides the seeder (an earlier smoke check uses 1,500 rows).

### Phase 9 — Export (P9-T01…P9-T08)
* **Classes:** `Report`, `BuildReportUseCase`, `ReportExporter`, `ReportExporterImpl`, `CsvReportWriter`, `PdfReportWriter`, `XlsxReportWriter`, `ReportsScreen/ViewModel/UiState`.
* **Expectations:** `FEATURES.md` F-08 file contents exactly; XLSX hand-built (§6).
* **Verification:** `TESTING.md` §10; manual XLSX check in three applications recorded.

### Phase 10 — Journal (OPTIONAL, POSTPONED)
Not part of the MVP. It can only happen **after Phase 11** (so `TASKS.md` lists it after P11-T07). Tasks P10-T01…P10-T04 exist in `TASKS.md` but **must not be started** unless the project owner approves, the MVP is complete, and `FeatureFlags.JOURNAL` is wired to remove every entry point.

### Phase 11 — Reliability and backup (P11-T01…P11-T07)
* **Classes:** `BackupModels`, `BackupSerializer`, `BackupValidator`, `DataManagementRepository(+Impl)`, `BackupRestoreScreen/ViewModel/UiState`, backup XML rules, `DebugDataSeeder` (debug source set only).
* **Expectations:** `DATABASE.md` §13; `FEATURES.md` F-10; manifest has no `INTERNET`.
* **Verification:** `TESTING.md` §9, §11, §12.1; the offline script of §9.2 performed and recorded.

### Phase 12 — Cloud (NOT SCHEDULED)
Documented in `ROADMAP.md` as post-MVP. **No tasks exist.** Do not add Firebase or networking.

### Phase 13 — Final testing and release (P13-T01…P13-T05)
* **Expectations:** regression, accessibility and adaptive passes; release build; docs reconciled; no `PlaceholderScreen` left.
* **Verification:** `ROADMAP.md` Phase 13 completion criteria.

---

## 6. Risk areas and fallbacks

| Risk | What to do | Fallback |
|---|---|---|
| **XLSX writer** (hand-built OOXML via `ZipOutputStream` + XML) could trigger a “repair” prompt | Implement the **minimal** part set listed in `TESTING.md` §10 (content types, root rels, workbook, workbook rels, styles with 3–4 cell styles, 3 worksheets with inline strings and numeric cells). Validate by parsing every part and by opening in 3 applications | If it cannot be made reliable within the task, **stop and ask**; the owner may accept CSV only (`ROADMAP.md`) |
| **PDF layout** with `PdfDocument` | Fixed A4 (595 × 842 pt), margins 40, fixed column widths, one-line rows, repeated header, footer page numbers | Simplify the table (fewer columns) |
| **Paging 3 + separators** | Use `insertSeparators` to add `DayHeaderItem`s | If separators cause trouble, ship a flat list without headers and record it in `DECISIONS.md` |
| **Window-size detection** differs between devices and windowing modes | Only `rememberKabanLayout` reads `LocalConfiguration.screenWidthDp/screenHeightDp` | If it misreports in a windowing mode, switch to `LocalWindowInfo.current.containerSize` inside `rememberKabanLayout` only |
| **Dialog destinations + Hilt** | `hiltViewModel()` inside a `dialog<>` destination uses that destination's back-stack entry; this works | If a screen-size dialog is clipped, set `DialogProperties(usePlatformDefaultWidth = false)` |
| **Toolchain mismatch** | Follow §2.2 | Stop and report |
| **Time pressure** | The SHOULD items are optional; the MVP is defined in `PROJECT_OVERVIEW.md` §6 | Drop SHOULD tasks |

---

## 7. Definition of done for any task

Builds; the task's tests pass; `./gradlew verifyRules test lint` pass; previews exist at the required widths (for UI tasks); strings/colours/dimensions follow the rules; **no file outside the task's list changed**; the report (modified files, results, blockers) is delivered.

## 8. Phase gate procedure

1. All tasks of the phase done and committed.
2. Run `./gradlew verifyRules test lint assembleDebug`; for phases with instrumented tests also `./gradlew connectedDebugAndroidTest` on an emulator.
3. Tick each acceptance criterion of the phase in `ROADMAP.md` **with evidence** (command output or a note) in `docs/PROGRESS.md` (date, commit, commands, results, deviations).
4. Re-read the documents touched by the phase; if code and docs disagree, fix one (ask the owner if unsure).
5. Update the status table in `README.md`.
6. Tag the commit `phase-NN` (the human does this).
