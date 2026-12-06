# NAVIGATION.md — Kaban Navigation

**Status:** Source of truth for screens, routes, arguments and navigation behaviour.
**Related:** `DESIGN_SYSTEM.md` §11 (navigation chrome by width), `ARCHITECTURE.md` §8 (screens/ViewModels), `FEATURES.md` (screen contents).
**Code location:** `app/src/main/java/com/kaban/app/navigation/`

---

## 1. Principles

1. **One `NavHost`**, one activity (`MainActivity`), type-safe routes (Navigation Compose with `@Serializable` route classes).
2. **No login gate.** The app never requires an account. First launch shows onboarding; afterwards it opens the Dashboard.
3. **Onboarding is not a route.** `MainActivity` shows `OnboardingScreen` *instead of* the `NavHost` while `UserPreferences.onboardingCompleted == false`. When the flag becomes true the `NavHost` is shown with start destination `Dashboard`. This keeps the graph's start destination constant.
4. **Editors are dialog destinations** (`dialog<Route>()` in the NavHost) rendered by `EditorContainer` (`DESIGN_SYSTEM.md` §8.4): full screen on compact widths, centred card otherwise. This gives Back handling and process-death restore for free.
5. **One list drives all navigation chrome:** the `TopLevelDestination` enum feeds the floating bar, the rail and the sidebar.
6. The Add action (centre button / rail FAB / sidebar button) is **global**: it always opens `TransactionEditor` for a new transaction.

---

## 2. Navigation classes (`navigation/`)

| Class / file | Responsibility |
|---|---|
| `Route.kt` | All `@Serializable` route classes (§4) |
| `TopLevelDestination` | Enum `HOME`, `TRANSACTIONS`, `BUDGETS`, `SAVINGS`, `MORE`; each has `route: Route`, `labelRes`, `icon`, `selectedIcon`; function `fromRoute(route)` maps any route to its owning tab (§5) |
| `KabanNavHost` | Declares every destination, wires screens, handles tab switching and editor results |
| `KabanScaffold` | Chooses the chrome with `KabanLayout.navigationStyle`, hosts `SnackbarHost` (collecting `SnackbarController.messages`), places content in `ContentContainer`, provides `LocalOnOpenMore` |
| `KabanFloatingNavBar`, `KabanNavigationRail`, `KabanSidebar` | Chrome components (`DESIGN_SYSTEM.md` §11.3) |
| `ContentContainer` | Centres content and applies the max width and horizontal margin for the current `KabanLayout` |
| `PlaceholderScreen` | **Temporary** screen used in Phase 2 for destinations not built yet (title + empty-state text). Each placeholder is removed in the phase that builds the real screen. Phase 13 verifies none remain |

`KabanTopBar` and `LocalOnOpenMore` are in `core/designsystem/components/TopBar.kt` (`DESIGN_SYSTEM.md` §12).

---

## 3. Screen inventory

| Screen | Route class | Type | Responsibility (see `FEATURES.md` for detail) |
|---|---|---|---|
| Onboarding | *(none — shown by `MainActivity`)* | Full screen | Choose currency, optional opening balance, finish |
| Dashboard | `Dashboard` | Top-level (HOME) | Balance, summaries, budget overview, charts, recent transactions |
| Transactions | `Transactions` | Top-level (TRANSACTIONS) | History: search, filter, sort, month browsing, list/detail |
| Transaction editor | `TransactionEditor` | Dialog | Create / edit / delete a transaction (income, expense, savings) |
| Budgets | `Budgets` | Top-level (BUDGETS) | Monthly budget list with meters, month stepper |
| Budget editor | `BudgetEditor` | Dialog | Create, change amount, end, delete a budget |
| Savings | `Savings` | Top-level (SAVINGS) | Savings goals list with meters |
| Goal detail | `GoalDetail` | Screen | One goal: progress, deposit/withdraw buttons, contribution history, edit/archive/delete |
| Goal editor | `GoalEditor` | Dialog | Create / edit a goal |
| More | `More` | Top-level (MORE) | Menu: Categories, Reports, Backup & Restore, Settings, About (and Journal when enabled) |
| Reports | `Reports` | Screen (MORE family) | Pick a date range; export PDF, Excel, CSV |
| Categories | `Categories` | Screen (MORE family) | List, create, edit, archive, delete categories |
| Category editor | `CategoryEditor` | Dialog | Create / edit a category; delete flow with reassignment |
| Backup & Restore | `BackupRestore` | Screen (MORE family) | Export JSON, import JSON, delete all data |
| Settings | `Settings` | Screen (MORE family) | Theme, currency (read-only), links |
| About | `About` | Screen (MORE family) | Version, licences, privacy statement |
| Journal *(optional, Phase 10)* | `Journal` | Screen (MORE family) | List and search journal entries |
| Journal editor *(optional)* | `JournalEditor` | Dialog | Create / edit an entry |

---

## 4. Routes and arguments (all `@Serializable`, in `Route.kt`)

| Route | Arguments | Notes |
|---|---|---|
| `Dashboard` | none | `object` |
| `Transactions` | `initialType: String? = null` (a `TransactionType` name), `initialCategoryId: String? = null`, `initialMonth: String? = null` (`yyyy-MM`) | Pre-applies filters, used for cross-links |
| `TransactionEditor` | `transactionId: String? = null`, `type: String? = null` (a `TransactionType` name), `goalId: String? = null` | `transactionId` set → edit mode. For a new entry, `type` defaults to `EXPENSE` when null. `goalId` pre-selects a goal for savings types |
| `Budgets` | none | `object` |
| `BudgetEditor` | `budgetId: String? = null`, `month: String` (`yyyy-MM`, required) | `month` is the month being viewed: it is the start month for a new monthly budget and the effective month for an amount change |
| `Savings` | none | `object` |
| `GoalDetail` | `goalId: String` | Required |
| `GoalEditor` | `goalId: String? = null` | Null = create |
| `More`, `Reports`, `Categories`, `BackupRestore`, `Settings`, `About` | none | `object`s |
| `CategoryEditor` | `categoryId: String? = null`, `kind: String? = null` (a `CategoryKind` name) | `kind` required (by the screen) when creating |
| `Journal`, `JournalEditor(entryId: String? = null)` | — | Optional, Phase 10 |

Rules: ids and enum names are passed as `String` (**enum-typed route arguments are avoided on purpose**; `Route.kt` provides helper functions such as `Transactions.initialTypeOrNull(): TransactionType?` that return the enum constant whose `name` equals the text, or null for unknown text); arguments never carry money values or objects; screens load data by id from their ViewModel (via `SavedStateHandle.toRoute<...>()`).

---

## 5. Navigation hierarchy

```mermaid
flowchart TD
    START([App launch]) --> SPLASH[Splash: wait for preferences]
    SPLASH -->|onboardingCompleted = false| ONB[Onboarding - outside NavHost]
    ONB -->|Finish| NAVHOST
    SPLASH -->|onboardingCompleted = true| NAVHOST

    subgraph NAVHOST[NavHost - start destination Dashboard]
        direction TB
        subgraph HOME[HOME tab]
            DASH[Dashboard]
        end
        subgraph TX[TRANSACTIONS tab]
            TXL[Transactions]
        end
        subgraph BUD[BUDGETS tab]
            BL[Budgets]
        end
        subgraph SAV[SAVINGS tab]
            SL[Savings] --> GD[GoalDetail]
        end
        subgraph MORE[MORE tab]
            MO[More] --> REP[Reports]
            MO --> CAT[Categories]
            MO --> BR[BackupRestore]
            MO --> SET[Settings]
            MO --> ABT[About]
            MO -.optional.-> JRN[Journal]
        end
    end

    ADD((Add action)) -.global.-> TE
    DASH -->|row tap| TE
    TXL -->|row tap / Edit| TE
    GD -->|Deposit / Withdraw| TE
    BL -->|FAB / card tap| BE
    SL -->|Add goal| GE
    GD -->|Edit| GE
    CAT -->|Add / row tap| CE
    JRN -.optional.-> JE

    TE[[TransactionEditor - dialog]]
    BE[[BudgetEditor - dialog]]
    GE[[GoalEditor - dialog]]
    CE[[CategoryEditor - dialog]]
    JE[[JournalEditor - dialog - optional]]

    DASH -->|budget card| BL
    DASH -->|View all / donut slice| TXL
    BL -->|Spent amount tap| TXL
    GD -.history rows.-> TE
```

Tab ownership (`TopLevelDestination.fromRoute`):

| Route | Selected tab |
|---|---|
| `Dashboard` | HOME |
| `Transactions`, `TransactionEditor` | TRANSACTIONS (the editor does not change the highlighted tab; it keeps the tab of the screen beneath it) |
| `Budgets`, `BudgetEditor` | BUDGETS |
| `Savings`, `GoalDetail`, `GoalEditor` | SAVINGS |
| `More`, `Reports`, `Categories`, `CategoryEditor`, `BackupRestore`, `Settings`, `About`, `Journal`, `JournalEditor` | MORE |

---

## 6. Navigation behaviour

| Topic | Rule |
|---|---|
| Start | Splash screen (`androidx.core:core-splashscreen`) stays visible until `MainViewModel` has loaded preferences. Then Onboarding or the NavHost (§1.3) |
| Switching tabs | `navController.navigate(route) { popUpTo(Dashboard) { saveState = true }; launchSingleTop = true; restoreState = true }`. Each tab keeps its own back stack and scroll position |
| Back | From a non-Home tab, Back goes to Home; from Home, Back exits the app. From a detail screen or More-family screen, Back goes to the previous screen |
| Opening More (Compact) | The top bar’s ⋯ icon (provided as `LocalOnOpenMore`) navigates to `More` as a tab switch |
| Editors | Opened with `navController.navigate(TransactionEditor(...))`. On **successful save** the editor calls `popBackStack()`. “Save & add another” does **not** pop; it resets the form. Back/close discards unsaved input silently if the form is untouched; if it has unsaved changes the editor asks via `ConfirmDialog` (“Discard changes?”) |
| Result delivery | Editors do **not** return results. The screen beneath updates automatically because it observes Room `Flow`s |
| Cross-links | Dashboard budget card → `Budgets`; Dashboard “View all” → `Transactions()`; donut slice tap → `Transactions(initialType = "EXPENSE", initialCategoryId = id, initialMonth = currentMonth)`; Budgets “Spent” tap → `Transactions(initialType = EXPENSE, initialCategoryId = budget.categoryId, initialMonth = …)` |
| Re-selecting the current tab | Scrolls its list to the top (screens expose this by observing a `reselectEvents` flow from the scaffold; **optional in the MVP**) |
| Process death | `NavHost` restores the back stack. ViewModels restore form drafts and filters from `SavedStateHandle` |
| Deep links | None in the MVP |
| Lock screen | None in the MVP (biometric lock is post-MVP) |
| Unknown / missing ids | If an editor or detail screen cannot find its entity (`NotFound`), it shows `ErrorState` with a “Close” action that pops |

---

## 7. Adaptive navigation rules

The chrome is chosen only by `KabanLayout.navigationStyle` (`DESIGN_SYSTEM.md` §11.1). In summary:

| Window | Navigation |
|---|---|
| Width `COMPACT` | `FLOATING_BAR` (Home, Transactions, raised Add, Budgets, Savings); More via top-bar ⋯ |
| Width `MEDIUM`, or any width ≥ 600 dp with `COMPACT` height (phone landscape) | `RAIL` (80 dp) with Add button on top and More at the bottom |
| Width `EXPANDED` (and height not `COMPACT`) | `SIDEBAR` (80 ↔ 240 dp toggle) with the extended Add button and More at the bottom |

Behavioural requirements:
1. Changing the window size at runtime (rotation, split-screen, resize) switches chrome **without** losing the current destination, its scroll position, or form input.
2. The current destination is highlighted identically in all three chromes.
3. On `COMPACT` the floating bar is visible on all non-dialog destinations; content has 88 dp bottom padding.
4. Editors never show navigation chrome (they are dialog destinations above it).
5. On `EXPANDED`, the Transactions destination shows the two-pane layout internally (selected id kept in `TransactionsViewModel`, not in the navigation back stack).

---

## 8. Navigation testing hooks

* `KabanNavHost` takes a `NavHostController` parameter so Compose tests can supply `TestNavHostController`.
* Every top-level chrome item has `Modifier.testTag("nav_<destination lowercase>")` (for example `nav_home`, `nav_transactions`, `nav_add`, `nav_more`).
* Required navigation tests are listed in `TESTING.md` §7.
