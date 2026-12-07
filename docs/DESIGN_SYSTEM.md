# DESIGN_SYSTEM.md — Kaban Design System

**Status:** Source of truth for visual design, components and responsive behaviour.
**Related:** `ARCHITECTURE.md` (where files live), `NAVIGATION.md` (navigation chrome), `FEATURES.md` (screen contents).
**Code location:** `app/src/main/java/com/kaban/app/core/designsystem/` (`theme/`, `adaptive/`, `components/`, `charts/`).

---

## 1. Design philosophy — “ash and ember”

Kaban combines two sources (from the analysis reports):

| From | What we take |
|---|---|
| **AshNotes** (verified in its report) | Dark ash neutral surfaces, violet “ember” brand accent, Bricolage Grotesque (display) + Instrument Sans (body), tabular figures for amounts, 4 dp spacing grid, shape scale 8/12/20/24 dp, the **Budget Meter** with a pace tick, strict “no colour literals outside `Color.kt`” discipline |
| **Xpensify** (verified in its report) | Card-based dashboard (greeting, three summary cards, daily bar chart, category donut, recent list), floating pill navigation with a raised centre Add button, an expanding side rail on large screens, light and dark themes, layout-matched skeleton loaders, strong accessibility semantics |

**Principles**

1. **Calm, not alarming.** Ordinary spending is shown in normal text colour. Coral is reserved for *over budget* and destructive actions.
2. **Meaning never depends on colour alone.** Always pair colour with a sign, icon or text.
3. **Adaptive, not stretched.** Larger windows get different layouts (§11), never a wider phone screen.
4. **One place for every value.** Colours only in `Color.kt`, dimensions only in `Spacing.kt`/`Shape.kt`, strings only in `strings.xml`.
5. **Dark-first, light equally supported.** The theme follows the system by default (`ThemeMode.SYSTEM`).
6. **Material 3 with a custom colour scheme.** Dynamic colour (Material You) is **disabled** to keep brand identity.

---

## 2. Themes

`KabanTheme(themeMode, content)` resolves dark/light (`SYSTEM` uses `isSystemInDarkTheme()`), builds a Material 3 `ColorScheme` from §3.1/§3.2, supplies `KabanColors` (extended tokens, §3.3) through a `CompositionLocal` (`LocalKabanColors`), and supplies typography, shapes and `KabanSpacing`. Access in code: `MaterialTheme.colorScheme`, `MaterialTheme.typography`, `MaterialTheme.shapes`, `KabanTheme.colors`, `KabanTheme.spacing`.

---

## 3. Colour

### 3.1 Dark theme tokens

| Token | Hex | Material 3 role / use |
|---|---|---|
| `background` | `#121116` | `background` — screen background |
| `surface` | `#1A1922` | `surface` — cards, sheets |
| `surfaceRaised` | `#232130` | `surfaceContainerHigh` — chips, inputs, raised cards, selected rows |
| `outline` | `#312E3F` | `outlineVariant` — dividers and card borders (**decorative only**) |
| `outlineStrong` | `#8A859C` | `outline` — input borders, focus-less UI boundaries (4.9:1 on surface) |
| `onSurface` | `#EAE7F1` | `onSurface`, `onBackground` — primary text |
| `onSurfaceMuted` | `#A39FB4` | `onSurfaceVariant` — secondary text (6.8:1 on surface) |
| `primary` | `#A58BFF` | `primary` — buttons, links, selected nav (6.4:1 on surface) |
| `onPrimary` | `#121116` | `onPrimary` — text on primary (6.9:1) |
| `primaryContainer` | `#3A2A80` | `primaryContainer` — selected chips, nav indicator |
| `onPrimaryContainer` | `#E4DCFF` | `onPrimaryContainer` |
| `error` / `over` | `#E9795A` | `error` — over budget, destructive (6.1:1 on surface) |
| `onError` | `#121116` | `onError` |

### 3.2 Light theme tokens

| Token | Hex | Material 3 role / use |
|---|---|---|
| `background` | `#F6F4F9` | `background` |
| `surface` | `#FFFFFF` | `surface` |
| `surfaceRaised` | `#EFECF4` | `surfaceContainerHigh` |
| `outline` | `#DAD5E3` | `outlineVariant` (decorative only) |
| `outlineStrong` | `#6F698A` | `outline` (5.2:1 on surface) |
| `onSurface` | `#1C1A23` | `onSurface`, `onBackground` |
| `onSurfaceMuted` | `#5E5970` | `onSurfaceVariant` (6.7:1 on surface, 5.7:1 on raised) |
| `primary` | `#6A3FE8` | `primary` (6.0:1 on surface) |
| `onPrimary` | `#FFFFFF` | `onPrimary` (6.0:1) |
| `primaryContainer` | `#E7DFFF` | `primaryContainer` |
| `onPrimaryContainer` | `#2A1670` | `onPrimaryContainer` |
| `error` / `over` | `#B53C20` | `error` (5.8:1 on surface, 5.0:1 on raised) |
| `onError` | `#FFFFFF` | `onError` |

### 3.3 Extended tokens (`KabanColors`)

| Token | Dark | Light | Meaning |
|---|---|---|---|
| `income` | `#4ADE9A` | `#0B7A4B` | Income amounts and “on track” (Xpensify emerald, as a semantic colour) |
| `savings` | `#4CC9D6` | `#08707A` | Savings deposits/withdrawals and goals |
| `warning` | `#E8B04A` | `#8A5A00` | “Near limit” (80–99%) |
| `ember` | `#875FFF` | `#875FFF` | Brand colour for **decorative** use only (logo, glow, large graphics ≥ 3:1). **Never for text** |
| `heroGlow` | `#875FFF` at 18% alpha | `#875FFF` at 10% alpha | Soft radial glow behind the dashboard balance card |

All text/background pairs above were checked for WCAG AA (≥ 4.5:1 for text). Re-verify with the contrast checker in task P1-T05 and record the result in `docs/PROGRESS.md`. If a pair fails, adjust the **token**, never the component.

### 3.4 Semantic usage rules

| Situation | Colour | Also shown |
|---|---|---|
| Income amount | `income` | Leading `+` and an up-arrow icon in the row |
| Expense amount | `onSurface` (normal text colour) | Leading `−` (U+2212) |
| Savings deposit / withdrawal amount | `savings` | No sign; a “deposit” (arrow into box) or “withdrawal” (arrow out of box) icon and the words “Deposit” / “Withdrawal” in the subtitle |
| Budget under pace / on pace | `primary` meter | Percent text |
| Near limit (≥ 80%) | `warning` meter | Warning icon + “Near limit” |
| Over budget (> 100%) | `error` | Alert icon + “Over budget by ₱X” |
| Negative available balance | `error` text | Text “Your balance is below zero” |
| Destructive button | `error` | Label (“Delete”) |

### 3.5 Category palette (10 colours, colour-blind-safe; user picks one per category/goal)

| # | Hex | # | Hex |
|---|---|---|---|
| 1 | `#E69F00` | 6 | `#D55E00` |
| 2 | `#56B4E9` | 7 | `#CC79A7` |
| 3 | `#009E73` | 8 | `#999999` |
| 4 | `#F0E442` | 9 | `#8E7CC3` |
| 5 | `#0072B2` | 10 | `#4DB6AC` |

Stored in the database as signed ARGB `Int` (alpha `FF`). Icon chips draw the colour as a **filled circle at 20% alpha with the icon in the full colour** on dark; on light, the circle is 16% alpha. Charts always label segments, so colour is never the only signal.

---

## 4. Typography

Fonts are **bundled** in `res/font/` (never downloaded; the app must look identical offline).

| Family | Files (lowercase, in `res/font/`) | Used for |
|---|---|---|
| Bricolage Grotesque | `bricolage_grotesque_medium.ttf`, `bricolage_grotesque_semibold.ttf`, `bricolage_grotesque_bold.ttf` | Display, headline, hero amounts |
| Instrument Sans | `instrument_sans_regular.ttf`, `instrument_sans_medium.ttf`, `instrument_sans_semibold.ttf` | Title, body, label |

Both are open-licence (OFL) fonts from Google Fonts. **The developer downloads and places the files manually** (see task P1-T04). If a file is missing, use `FontFamily.SansSerif` temporarily and note it in `docs/PROGRESS.md`.

| Style (Material 3 slot) | Family / weight | Size / line height (sp) | Use |
|---|---|---|---|
| `displayLarge` | Bricolage Bold | 40 / 48 | Hero balance on compact |
| `displayMedium` | Bricolage Bold | 48 / 56 | Hero balance on Medium and Expanded |
| `headlineMedium` | Bricolage SemiBold | 28 / 36 | Screen titles |
| `headlineSmall` | Bricolage SemiBold | 24 / 32 | Section titles on large screens |
| `titleLarge` | Instrument SemiBold | 20 / 28 | Card titles, dialog titles |
| `titleMedium` | Instrument SemiBold | 16 / 24 | Row titles, list headers |
| `bodyLarge` | Instrument Regular | 16 / 24 | Main text |
| `bodyMedium` | Instrument Regular | 14 / 20 | Secondary text, row subtitles |
| `labelLarge` | Instrument Medium | 14 / 20 | Buttons, chips |
| `labelMedium` | Instrument Medium | 12 / 16 | Captions, chart labels |
| `labelSmall` | Instrument Medium | 11 / 16 | Overlines (use sparingly) |

**Amounts always use tabular figures** (`fontFeatureSettings = "tnum"`) so digits align in columns. Text sizes use `sp` and must remain usable at 200% font scale (§10).

---

## 5. Spacing (`KabanSpacing`, 4 dp grid)

| Token | dp | Use |
|---|---|---|
| `xs` | 4 | Icon-to-text gaps |
| `s` | 8 | Tight vertical gaps, chip gaps |
| `m` | 12 | Row inner padding |
| `l` | 16 | Card padding (compact), standard gap |
| `xl` | 24 | Section gaps, card padding (Medium+: 20), screen margin (Medium) |
| `xxl` | 32 | Screen margin (Expanded), large section gaps |
| `xxxl` | 48 | Empty-state vertical padding |

| Window width | Screen horizontal margin | Gap between cards (gutter) | Max content width (`ContentContainer`) |
|---|---|---|---|
| Compact | 16 dp | 12 dp | full width |
| Medium | 24 dp | 16 dp | 840 dp |
| Expanded | 32 dp | 24 dp | 1200 dp, centred |

Forms and editors never exceed **560 dp** wide. Minimum touch target everywhere: **48 × 48 dp**.

---

## 6. Shapes (`KabanShapes`)

| Token | Radius | Use |
|---|---|---|
| `small` | 8 dp | Chips, small buttons, input corners |
| `medium` | 12 dp | Inputs, list-row highlights, snackbars |
| `large` | 20 dp | Cards, dialogs |
| `extraLarge` | 24 dp | Hero card, editor surface |
| `pill` | 50% (fully rounded) | Floating navigation bar, FAB-style Add button, segmented controls |

---

## 7. Elevation and surfaces

Kaban uses **tonal layering**, not heavy shadows.

| Level | Surface | Shadow |
|---|---|---|
| 0 | `background` | none |
| 1 | `surface` cards (1 dp `outline` border in both themes) | none |
| 2 | `surfaceRaised` (inputs, chips, selected rows) | none |
| 3 | Floating navigation bar, dialogs | 6 dp tonal elevation + soft shadow |

The dashboard hero card sits on `surface` with a `heroGlow` radial gradient from its top-start corner. No other gradients.

### 7.1 App frame and screen layout foundations (apply to **every** screen)

These rules exist because screens built independently drift apart (white gaps, different margins). They are mandatory.

| Topic | Rule |
|---|---|
| Root background | `MainActivity` wraps **everything** (onboarding and the app) in `KabanTheme { Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background, contentColor = MaterialTheme.colorScheme.onBackground) { … } }`. No screen sets its own background colour, and none uses `Color.White`, `Color.Black`, `Color(0x…)` or `Color.Unspecified` |
| Window background | The window background (visible behind the IME, during resize and at start-up) must match the theme: `res/values/themes.xml` (light) and `res/values-night/themes.xml` (dark) set `android:windowBackground` to `#F6F4F9` / `#121116` (XML colour resources are allowed). The in-app theme setting still wins through the root `Surface` |
| Top bar | `KabanTopBar` is **full-bleed**: background `surface`, a 1 dp `outline` divider at the bottom, status-bar inset handled inside it. Its content (title, icons) starts at the screen margin (§5). Height 64 dp below the status bar |
| Screen body | Every screen is `Column { KabanTopBar(...); ContentContainer { body } }`. **`ContentContainer` is the only place that applies the horizontal screen margin (16 / 24 / 32 dp) and the max width.** Screen bodies, `LazyColumn`s and `LazyVerticalGrid`s must **not** add their own horizontal padding; they use `contentPadding` for vertical spacing only. Result: the left edge of the title, the month stepper, every card, every row icon and every chip is at the same x position |
| Vertical rhythm | 12 dp (`KabanSpacing.m`) between the top bar and the first element; gutter (12 / 16 / 24 dp) between cards; 24 dp between sections |
| Bottom clearance | When `navigationStyle == FLOATING_BAR`, scrolling content gets bottom `contentPadding` of 88 dp + the system navigation-bar inset so the last item is never hidden behind the bar. The scaffold exposes it as `LocalChromeBottomPadding` (a `staticCompositionLocalOf<Dp>`) |
| Cards and steppers | `MonthStepper` and cards fill the container width (same width on Dashboard, Budgets and Transactions) |
| Empty states | Title in `onSurface`, message in `onSurfaceMuted`; both must be clearly readable on the background in dark and light themes |
| Filter chips | Use Material 3 `FilterChip` styled with the theme (`primaryContainer` when selected); aligned to the screen margin |
| Hard-coded colours | Forbidden outside `Color.kt` and the category palette (`verifyRules` VR-7) |


---

## 8. Components

All sizes in dp. All components are in `core/designsystem/components/` and listed in §12.

### 8.1 Buttons
| Component | Spec |
|---|---|
| `KabanPrimaryButton` | Height 48, **pill** shape, `primary` fill, `onPrimary` label (`labelLarge`), horizontal padding 24. Disabled: 38% alpha. Loading state shows a 20 dp circular progress and ignores clicks |
| `KabanSecondaryButton` | Same size; transparent fill, 1 dp `outlineStrong` border, `primary` label |
| `KabanTextButton` | Text only, `primary` label, min height 48 |
| `KabanDestructiveButton` | As primary but `error`/`onError` |
| Icon buttons | 48 × 48 hit area, 24 icon, always with a `contentDescription` |

### 8.2 Cards
| Component | Spec |
|---|---|
| `SummaryCard(label, amountText, icon, accent)` | `surface`, `shape.large`, 1 dp `outline` border, padding 16 (Medium+: 20). Top row: 32 dp icon in a tinted circle + `labelMedium` label. Below: amount in `titleLarge` with tabular figures. `accent` = `income`, `savings` or `onSurface` |
| `BalanceHeroCard` (feature component) | `surface`, `shape.extraLarge`, `heroGlow`. Label “Available balance” (`labelLarge`, muted). Amount in `displayLarge` (compact) / `displayMedium` (Medium+). Below: line “Total funds ₱X, of which ₱Y is in savings” (`bodyMedium`) |
| Generic content card (`KabanCard`) | `surface`, `shape.large`, 1 dp `outline` border, padding per §5, optional title row and trailing action |

### 8.3 Inputs
| Component | Spec |
|---|---|
| `MoneyField` | Outlined, height 56, `shape.medium`, `outlineStrong` border (2 dp `primary` when focused, 2 dp `error` on error). Leading currency symbol. Numeric keyboard (`KeyboardType.Decimal`). Value is text; no live reformatting that moves the cursor. Supporting text shows the error message below. Text in `headlineSmall` + tabular figures |
| `KabanTextField` | Outlined, height 56 (multi-line grows to 120 for notes), label floats, character counter for limited fields (`description` 200, `note` 1000, names), error text below |
| `DateField` | Read-only field that opens the Material 3 `DatePickerDialog`. `SelectableDates` allows only dates **≤ today** |
| `SegmentedTypeSelector` | Pill-shaped 3-segment control: Expense / Income / Savings. 48 dp high. Selected segment `primaryContainer` fill + check icon |
| `CategoryChip` | 32 dp visual height, 48 dp touch target (via padding), `shape.small`, icon + label. Selected: `primaryContainer` fill + `primary` border. Unselected: `surfaceRaised` |
| `CategoryPicker` | Wrapping row of `CategoryChip`s (FlowRow). Shows non-archived categories of the needed kind; the most recently used category first |
| `MonthStepper` | Row: previous icon button, centred month label (`titleMedium`), next icon button (disabled when the month is the current month). Tapping the label does nothing in the MVP |

### 8.4 Dialogs, editors and sheets
| Component | Spec |
|---|---|
| `ConfirmDialog(title, message, confirmLabel, destructive)` | M3 `AlertDialog` styled with `shape.large`; max width 560 |
| `EditorContainer(title, onClose, content, footer)` | Used by every editor destination (`dialog<>` in the NavHost). **Compact width and not short-height:** full-screen `surface` with a top bar (close icon at start, title) and a sticky footer for buttons. **Otherwise:** centred card, width = min(560, 90% of window), max height 90% of window, `shape.extraLarge`, scrollable body, sticky footer. Always handles Back = close. Applies IME padding so buttons stay visible |
| `FilterPanel` | An inline row of filter chips (Type, Category, Month/All time, Sort) at **all** widths; choosing categories opens a multi-select list in an M3 `ModalBottomSheet` at all widths. On Compact the chip row sits under the top bar and the search field expands from a top-bar icon; on Medium and Expanded the search field is always visible (see §11.4) |
| Snackbar | M3 `SnackbarHost` provided by `KabanScaffold`. Custom colours (**not** the default inverse light surface): container `surfaceRaised`, text `onSurface`, action label `primary`, 1 dp `outline` border, `shape.medium`. Horizontal margin = the screen margin; on Compact it sits above the floating bar (bottom offset = 88 dp + navigation-bar inset). Shown with `SnackbarDuration.Indefinite` and dismissed by the scaffold after **6 s**; a new message dismisses the current one first; undo action label “Undo” |

### 8.5 Transaction components
| Component | Spec |
|---|---|
| `TransactionRow(item, onClick, …)` | Min height 64. Leading 40 dp `CategoryIcon` circle (§3.5). Title = `description`, or the category name when empty, or “Savings deposit” / “Savings withdrawal” for savings rows (`titleMedium`, 1 line, ellipsis). Subtitle = category name · date (`bodyMedium`, muted; savings rows show “Deposit · Goal name”). Trailing amount via `AmountText` (`titleMedium`). `contentDescription` is a full sentence (§10). Expanded width: table layout (Date, Description, Category, Amount columns) |
| `DayHeader(date)` | `labelLarge` muted date (e.g. “Tue, 5 Nov”), sticky in lists. **No day totals** (paged lists cannot compute them reliably); the period total is shown in the list's summary header instead |
| `AmountText(amountMinor, type, currency)` | Uses `MoneyFormatter.formatSigned`; colours per §3.4; tabular figures |
| `CategoryIcon(iconKey, colorArgb)` | Maps `icon_key` to a Material icon (unknown → `category`) |

### 8.6 Budget Meter (`BudgetMeter`)
Ported from AshNotes. Horizontal bar, height 12 dp, fully rounded, track `surfaceRaised`. Fill width = `min(fractionUsed, 1.0)`. Fill colour: `primary` when below 80%, `warning` from 80% to 100%, `error` above 100%. A **pace tick** (2 dp wide, 20 dp tall, `onSurface` at 70% alpha) is drawn at `elapsedFraction`. Fill animates over 400 ms **unless** system animations are disabled. Accessibility: `semantics { contentDescription = "Food budget, 66 percent used, 340 pesos remaining, on pace" }` and a `progressBarRangeInfo`. The same component is reused for savings goals (no pace tick: pass `elapsedFraction = null`; fill uses `savings` colour; complete goals show a check icon).

### 8.7 Charts (`core/designsystem/charts/`)
All charts are Compose `Canvas`. Shared maths lives in `ChartMath.kt` (single `niceMax` function — **do not duplicate it**). `niceMax(maxValue: Long): Long` returns 1 when `maxValue <= 0`, otherwise the smallest value of the form 1, 2, 5 or 10 times a power of ten that is `>= maxValue`.

| Component | Spec |
|---|---|
| `BarChart(daily: List<DailyTotal>, month, currency)` | One bar per calendar day of the month; height proportional to spending; y-axis max from `niceMax`; 3 horizontal gridlines (`outline`); x labels every 5th day (every day on Expanded width). Bar width ≥ 6 dp, corner radius 4 dp, colour `primary`; today’s bar uses `ember`-tinted outline. Tap a bar → tooltip with the date and amount. Height 160 dp (Compact), 200 dp (Medium+) |
| `DonutChart(slices: List<CategoryTotal>, centerLabel, currency)` | Ring thickness 24 dp; slices ordered by amount descending; at most 6 slices plus one grey “Other” slice combining the rest and any slice under 3%; centre shows total (`titleLarge`); **a legend list (colour dot + name + amount + percent) is always shown beside or below** and acts as the text alternative |
| Chart accessibility | Each chart has `contentDescription` summarising it (total and top three items) and each interactive element a label |

The line/trend chart is **post-MVP** and not specified here.

---

## 9. Loading, empty and error states

| State | Component | Spec |
|---|---|---|
| Loading | `ShimmerBox` + screen-specific skeletons | Placeholders match the final layout (hero card block, 3 summary blocks, 5 row blocks). Shimmer disabled when animations are off (static `surfaceRaised`) |
| Empty | `EmptyState(icon, title, message, actionLabel?, onAction?)` | Centred, 48 dp vertical padding, 64 dp icon in `onSurfaceMuted`, `titleLarge` title, `bodyMedium` message, optional `KabanPrimaryButton`. Every empty list screen offers the next action (e.g., “Add your first transaction”) |
| Error | `ErrorState(message, onRetry)` | Same layout as empty with an alert icon and a **Retry** button |
| Inline field error | Supporting text under field | `error` colour, with an error icon (not colour only) |
| Saving | Button loading state | Editor stays open; fields disabled while saving |

---

## 10. Accessibility requirements

1. **Touch targets** ≥ 48 × 48 dp.
2. **Contrast** ≥ 4.5:1 for text, ≥ 3:1 for UI boundaries and graphics (tokens in §3 were checked).
3. **Font scale:** every screen is usable at 200% font scale — layouts must wrap or scroll; no fixed-height text containers.
4. **Screen reader (TalkBack):**
   * Transaction rows read as full sentences in the form `<type label>, <amount>, <category or goal name>, <full date>, <description if any>`, for example “Expense, ₱250.50, Food & Dining, 2 Nov 2026, Lunch”.
   * `BudgetMeter` exposes progress range and a descriptive label.
   * Charts have summaries; the donut legend is the alternative text.
   * Icon-only buttons have `contentDescription`.
   * Headings use `Modifier.semantics { heading() }`.
5. **Colour independence** (§3.4).
6. **Reduced motion:** read `Settings.Global.ANIMATOR_DURATION_SCALE`; when 0, skip meter animation, shimmer and transitions.
7. **Keyboard / pointer:** all interactive items are focusable with visible focus indicators (2 dp `primary` outline); hover state (`surfaceRaised`) for pointer devices; Esc closes editors; Enter submits single-line forms.
8. **Focus order** follows visual order; editors request focus on the amount field when opened for a new entry.

---

## 11. Responsive behaviour

### 11.1 Window classes (`KabanLayout`)

Decisions use the **window** size, read from `LocalConfiguration.current.screenWidthDp` / `screenHeightDp` (an activity's configuration reflects its current window, so split-screen, foldables and resizable desktop windows work). No extra adaptive library is needed.

| Width class | Window width | Height class | Window height |
|---|---|---|---|
| `COMPACT` | < 600 dp | `COMPACT` | < 480 dp |
| `MEDIUM` | 600–839 dp | `MEDIUM` | 480–899 dp |
| `EXPANDED` | ≥ 840 dp | `EXPANDED` | ≥ 900 dp |

Widths of 1200 dp and more remain `EXPANDED`; the content max-width (1200 dp) keeps layouts readable. `rememberKabanLayout()` returns `KabanLayout(widthClass, heightClass)` with these derived values — the **only** place breakpoints appear:

| Derived value | Rule |
|---|---|
| `navigationStyle` | `widthClass == COMPACT` → `FLOATING_BAR`. Else if `heightClass == COMPACT` (phone landscape) → `RAIL`. Else `MEDIUM` → `RAIL`, `EXPANDED` → `SIDEBAR` |
| `editorPresentation` | `widthClass == COMPACT && heightClass != COMPACT` → `FULL_SCREEN`; otherwise `CENTERED_CARD` |
| `dashboardColumns` | `COMPACT` → 1, `MEDIUM` → 2, `EXPANDED` → 12-column grid (main 8, side 4) |
| `useTwoPaneTransactions` | `widthClass == EXPANDED` |
| `contentMaxWidth` | `COMPACT` → unbounded, `MEDIUM` → 840 dp, `EXPANDED` → 1200 dp |
| `screenMargin`, `gutter` | §5 |

`LayoutRules` (pure functions, unit-tested, no Compose imports) holds the logic: `widthClass(widthDp: Int)`, `heightClass(heightDp: Int)`, `navigationStyle(width, height)`, `editorPresentation(width, height)`, `dashboardColumns(width)`, `cardGridColumns(width): Int` (1 / 2 / 3 for COMPACT / MEDIUM / EXPANDED), `contentMaxWidthDp(width): Int?` (null = unbounded), `screenMarginDp(width)` (16 / 24 / 32), `gutterDp(width)` (12 / 16 / 24). `rememberKabanLayout()` measures the window and calls them. For tests, `LocalKabanLayoutOverride` (a `CompositionLocal<KabanLayout?>`, default `null`) lets a test force a layout: when non-null, `rememberKabanLayout()` returns it.

Screens must read these values from `KabanLayout` and **never compare raw dp values**.

### 11.2 Scenario table

| Scenario | Typical window | Result |
|---|---|---|
| Small phone, portrait (320–360 dp) | `COMPACT`/`MEDIUM` height | Floating bar, single column. 320 dp is the minimum supported width |
| Large phone, portrait (390–430 dp) | `COMPACT` | Same structure, 16 dp margins |
| Phone, landscape (~780–930 × 360–430 dp) | `MEDIUM`or`EXPANDED` width, `COMPACT` height | **Rail** (not a bottom bar), 2-column dashboard, editors as centred cards that scroll |
| Foldable unfolded / small tablet, portrait | `MEDIUM` | Rail 80 dp, 2-column dashboard |
| Tablet, landscape | `EXPANDED` | Sidebar, 12-column dashboard, two-pane transactions |
| Desktop-like (ChromeOS, DeX, freeform, desktop windowing) | `EXPANDED`, resizable | Sidebar, 1200 dp max content, keyboard shortcuts (below) |

### 11.3 Navigation chrome

| Style | Component | Spec |
|---|---|---|
| `FLOATING_BAR` | `KabanFloatingNavBar` | Pill, height 64, **horizontal margin = the screen margin (16 dp) on both sides**, width = min(480 dp, available width), centred, floats 12 dp above the system navigation-bar inset (never under the gesture area), `surface` + 1 dp `outline` border + elevation level 3. **Five equal-width slots** (`weight(1f)` each); the middle slot is reserved for the Add button so items are evenly spaced and the whole bar is symmetric. Each item: 24 dp icon above a one-line label (`labelSmall`, `maxLines = 1`, no wrapping, ellipsis) — labels must fit at 320 dp wide; when the system font scale is above 1.3 show icons only (labels remain in `contentDescription`). Items: Home, Transactions, **raised Add button (56 dp circle, `primary`, overlaps the bar by 12 dp)**, Budgets, Savings. Selected item shows a `primaryContainer` pill indicator (32 dp high, sized to the icon with 16 dp horizontal padding, **always inside the bar with at least 4 dp clearance from its edges**) + label in `onSurface`. The **More** screen is opened from a top-bar icon (⋯) on every top-level screen. Content gets 88 dp bottom padding so nothing hides behind the bar |
| `RAIL` | `KabanNavigationRail` | M3 `NavigationRail`, width 80: header with logo mark; extended-looking Add `FloatingActionButton` at the top (icon only, 56 dp); items Home, Transactions, Budgets, Savings; **More at the bottom** |
| `SIDEBAR` | `KabanSidebar` | Collapsed 80 dp ↔ expanded 240 dp via a toggle button (state remembered in `rememberSaveable`; **not** hover-only, because touch devices have no hover; mouse hover may additionally show tooltips). Expanded: logo + name, extended Add button (“Add transaction”), items with icon + label, More at the bottom. Selected item uses `primaryContainer` |

All three are driven by the single `TopLevelDestination` enum (see `NAVIGATION.md` §2), so they cannot disagree.

### 11.4 Component behaviour by width

| Component / screen | Compact | Medium | Expanded |
|---|---|---|---|
| Top bar | Greeting or title (start), More icon (end) | Title only | Title + page actions (e.g., Export) |
| Dashboard layout | 1 column: hero → Income/Expense row (two cards side by side) → Savings card → budget overview → bar chart → donut → recent (5) | 2 columns: left = hero, 4 summary cards in a 2×2 grid, budget overview; right = bar chart, donut with legend beside, recent | 12-col: main (8) = hero, 4 summary cards in one row, bar chart (wide, label every day), budget overview; side (4) = donut with legend below, recent |
| Summary cards | Income, Expense two-up; Savings full width | 2×2 grid (Income, Expense, Savings, Net savings this month) | 4 across |
| Transactions | Single list; filter icon opens `FilterSheet`; search expands in the top bar | Single list; inline chip filter row and a visible search field | **Two-pane**: list (flex, with the inline chip filter row and search field above it) + detail pane (min 360 dp) showing the selected transaction with Edit/Delete |
| Add/Edit transaction | `EditorContainer` full screen | Centred card ≤ 560 dp | Centred card ≤ 560 dp |
| Budgets / Savings lists | Stacked cards | 2-column grid | 3-column grid |
| Reports | Form then preview | Form left, preview right | Same, wider preview |
| More / Settings | Full-screen list | List centred, max 560 | List centred, max 560 |
| Charts | Bar 160 dp tall; donut stacked above legend | Bar 200 dp; donut beside legend | Bar 200 dp; per-day labels |
| Dialogs | Width = min(560, window − 32) | same | same |
| Row density | 64 dp rows | 64 dp rows | 56 dp table rows |

### 11.5 Rules that prevent “stretched phone UI”

1. Forms and editors never exceed 560 dp; cards never exceed ~560 dp in grids of one.
2. At `EXPANDED`, a list screen is two-pane or table-like — never a single wide column.
3. Margins and gutters grow; font sizes do not (except the hero amount, §4).
4. **Orientation is never locked.** The manifest sets `resizeableActivity="true"` and declares a minimum window size of 320 × 320 dp (`<layout android:minWidth…>`).
5. State survives configuration changes (`rememberSaveable`, `SavedStateHandle`).
6. Desktop-like support: Ctrl+N opens the transaction editor, Ctrl+F focuses search on the Transactions screen, Esc closes editors and dialogs; hover and focus indicators are visible.

### 11.6 Preview requirements
Every `XContent` composable has previews for: Compact portrait (360 × 800), Medium (700 × 900), Expanded (1280 × 800), and phone landscape (800 × 360). Use `@Preview(widthDp, heightDp)`; if the Android Studio version provides `@PreviewScreenSizes`, it may be added in addition.

---

## 12. Component catalogue (canonical list — search here before creating any component)

| Name | File location (`core/designsystem/`) | Purpose |
|---|---|---|
| `KabanTheme`, `KabanColors`, `LocalKabanColors` | `theme/Theme.kt`, `theme/Color.kt` | Theme and extended colours |
| `KabanTypography` (the `Typography` value) | `theme/Type.kt` | §4 |
| `KabanShapes` | `theme/Shape.kt` | §6 |
| `KabanSpacing` | `theme/Spacing.kt` | §5 |
| `KabanLayout`, `LayoutWidth`, `LayoutHeight`, `NavigationStyle`, `EditorPresentation`, `rememberKabanLayout`, `LocalKabanLayoutOverride`, `LayoutRules` (pure functions used by tests) | `adaptive/KabanLayout.kt`, `adaptive/LayoutRules.kt` | §11.1 |
| `KabanPrimaryButton`, `KabanSecondaryButton`, `KabanTextButton`, `KabanDestructiveButton` | `components/Buttons.kt` | §8.1 |
| `KabanCard`, `SummaryCard` | `components/Cards.kt` | §8.2 |
| `MoneyField`, `KabanTextField`, `DateField`, `SegmentedTypeSelector`, `MonthStepper` | `components/Inputs.kt` | §8.3 |
| `CategoryChip`, `CategoryPicker`, `CategoryIcon`, `IconKeys` (key → icon map), `ColorPalette` (the 10 colours), `ColorPaletteGrid(selected, onSelect)`, `IconGrid(selected, onSelect)` (pickers used by the category and goal editors) | `components/Categories.kt` | §3.5, §8.3 |
| `ConfirmDialog`, `EditorContainer` | `components/Dialogs.kt` | §8.4 |
| `AmountText`, `TransactionRow`, `DayHeader` | `components/Transactions.kt` | §8.5 |
| `BudgetMeter`, `MeterState` (`NORMAL`, `WARNING`, `OVER`, `SAVINGS`, `COMPLETE`), `meterStateFor(fractionUsed: Double)` (`> 1.0` → `OVER`; `>= 0.8` → `WARNING`; else `NORMAL`) | `components/BudgetMeter.kt` | §8.6 |
| `EmptyState`, `ErrorState`, `ShimmerBox`, `SectionHeader` | `components/States.kt` | §9 |
| `KabanTopBar(title, onBack: (() -> Unit)? = null, actions)`, `LocalOnOpenMore` | `components/TopBar.kt` | Top bar. When `onBack` is null (top-level screen) **and** `KabanLayout.navigationStyle == FLOATING_BAR`, it automatically shows the ⋯ More icon that calls `LocalOnOpenMore`. When `onBack` is set it shows a back arrow. Height 64 dp, `headlineMedium` title on Medium+ and `titleLarge` on Compact |
| `BarChart`, `DonutChart`, `ChartMath` | `charts/` | §8.7 |
| `KabanFloatingNavBar`, `KabanNavigationRail`, `KabanSidebar`, `KabanScaffold`, `ContentContainer` | `navigation/` (chrome lives under `com.kaban.app.navigation`) | §11.3 |
| `UiText.asString()` extension | `UiTextExt.kt` | Resolve `UiText` in composables |

**Rule:** if a needed component is not listed, a task must say so explicitly; otherwise extend an existing component.

---

## 13. Motion

| Motion | Spec |
|---|---|
| Meter fill | 400 ms ease-out |
| Screen transitions | Default crossfade (no custom transitions in the MVP) |
| Editor open | Platform dialog animation |
| List item removal | Default `animateItem` (placement) |
| Reduced motion | All of the above are skipped when the system animation scale is 0 |
