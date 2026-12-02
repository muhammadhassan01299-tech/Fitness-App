# BELC Fitness — Implementation Plan

BELC Fitness is a local-first native Android fitness, nutrition, and personal wellness application built with Jetpack Compose and Material 3. It pairs the translucent liquid-glass visual architecture of your reference layout with the official BELC Fitness dark emerald brand identity and stores all user records privately on-device using Room.

## User Review & Critical Decisions

> [!IMPORTANT]
> Your Phase 1 answers shape the architecture below. Please review these key technical decisions before we begin building.

- **Confirmed Decision — Local Offline Persistence**: All workouts, meals, hydration, weight, body measurements, sleep, habits, journal entries, tasks, and goals are stored locally in Room SQLite with reactive Flow updates and DataStore preferences—zero cloud accounts or external keys required.
- **Confirmed Decision — Full Feature Suite Scope**: Includes all five primary tabs plus Onboarding, Safety Calculation Engine, Exercise Library & Workout Builder, Journal, Habits, Planner/Tasks, Analytics, Achievements, and CSV/JSON Data Export.
- **Confirmed Decision — Screenshot Glass Layout + BELC Emerald Palette**: Adopts the translucent dark glass cards, radial readiness/activity ring, 2x2 metric grid, atmospheric night sleep card, interactive hydration bottle gauge, and floating bottom navigation from your screenshot, styled with BELC Fitness tokens (`#070B09` background, `#18231D` glass surface, `#39D99A` emerald, `#9AF0C5` mint).
- **Confirmed Decision — English Only (First Release)**: All user-facing copy will be externalized into Android string resources in English so future languages can be added cleanly later.
- **AI Coach & Cloud Sync Posture**: Because cloud backend/AI was deferred in favor of local-only persistence, the app will **not** fabricate mock AI chat responses. Instead, local rule-based wellness insights, safety calculations, and progress summaries run offline, while the AI Coach entry point clearly explains that cloud AI connectivity is disabled in offline-only mode.
- **SDK & Dependency Alignment**: Retains the project's verified `minSdk = 24` / `compileSdk = 36` toolchain compatibility and uses a lightweight Kotlin manual dependency container (`AppContainer` + `ViewModelProvider.Factory`) rather than adding Hilt, avoiding annotation-processor version conflicts while keeping Clean Architecture boundaries strict.

---

## 1. Overview & Core Concept

- **What It Does**: A comprehensive personal health companion where users log and analyze workouts, custom routines, meals, hydration, sleep, weight/measurements, mood journals, daily habits, and tasks—guided by a safety-bounded fitness calculation engine that never fabricates metrics or prescribes unsafe targets.
- **Target Audience**: Everyday fitness beginners through disciplined athletes who want a private, offline-capable, zero-clutter dark wellness tracker on Android.
- **Key Value**: Combines trustworthy, transparent fitness math (clearly labeled estimates, safety floors, age/pregnancy safeguards, and non-weight goal support) with a refined, calming liquid-glass interface.

---

## 2. User Experience & Visual Design

### Key User Flows

1. **First-Run & Resumable Onboarding**:
   - Opens with the official BELC Fitness glossy emblem splash and welcome screen.
   - Multi-step, skippable setup: profile name/photo (via zero-permission Photo Picker), date of birth, optional gender (including "Prefer not to say"), height/weight, metric/imperial units, activity level, fitness goal (general fitness, strength, endurance, maintenance, or weight change), dietary preferences/allergies, and wellness disclaimer.
   - Enforces safety gates automatically: under-18 users never see adult BMI categories or weight-loss targets; pregnancy/breastfeeding mode blocks calorie-deficit plans; users can hide BMI and weight-centric metrics at any time.
2. **Home Dashboard (`Home` Tab)**:
   - Personalized greeting, daily focus pill, daily/weekly toggle, and date switcher.
   - Hero radial segmented ring inspired by the screenshot (showing daily goal completion or readiness/activity score based strictly on recorded data), surrounded by quick-action pills (`+ Water`, `+ Meal`, `Workout`, `+ Weight`, `+ Note`).
   - 2x2 glass metric tiles (Steps/Activity, Weight/Trend, Workout Minutes, Hydration %) plus atmospheric Sleep card, Habit streak card, and contextual shortcuts to **Planner**, **Analytics**, and **Achievements**.
3. **Fitness (`Fitness` Tab)**:
   - Segmented switcher across **Workouts**, **Exercise Library & Builder**, **Activity/Steps**, and **Weight & Body**.
   - Live Workout Player with start/pause/resume/finish controls, elapsed timer, rest countdown timer, per-set logging, and session summary.
   - Searchable Exercise Library filtered by muscle group, movement type, difficulty, equipment, and home/gym location, with form cues, common mistakes, safety notes, beginner/low-impact swaps, and custom exercise creation.
   - Workout Builder with reorderable exercises, target sets/reps/load/rest, and reusable templates.
   - Weight & Body Measurements log with optional waist, hips, chest, arm, thigh, neck, custom fields, trend chart, and non-weight milestone support.
4. **Nutrition (`Nutrition` Tab)**:
   - Interactive **Hydration Bottle Card** (inspired by your screenshot's visual water level indicator) with adjustable daily goal, custom cup sizes, quick-add buttons, edit/delete history, and 7-day trend.
   - Meal logger organized by Breakfast, Lunch, Dinner, Snacks, and custom categories, featuring a curated built-in local food catalog search, custom food creation, favorites, recent foods, meal templates, and allergen/dietary tags.
5. **Journal, Habits & Planner (`Journal` Tab)**:
   - Segmented switcher for **Journal**, **Habits**, and **Planner**.
   - Journal with mood/energy selectors, highlights, challenges, gratitude, tags, favorites, calendar filter, and full-text search.
   - Habits with custom schedules, completion calendar, weekly review, and timezone-fair streak logic that never shames missed days.
   - Planner with daily/weekly/monthly views, prioritized tasks, deadlines, categories, and recurring routines.
6. **Profile, Analytics & Controls (`Profile` Tab)**:
   - Calculation Engine transparency sheet (BMI screening note, Mifflin-St Jeor BMR, TDEE, estimated calorie/protein ranges, hydration estimate, and safety floor explanations).
   - **Analytics** hub with weekly/monthly accessible charts across weight, workouts, nutrition, hydration, sleep, and habits—explicitly annotating missing days rather than interpolating fake data.
   - **Achievements** milestone gallery, **Settings** (Dark/Light mode toggle, Metric/Imperial toggle, Hide Weight/BMI toggle, local reminder preferences), and **Privacy & Data Control** (CSV/JSON export and full local data reset with confirmation).

### Visual Identity & Theme

- **Aesthetic Direction**: Dark-first **Liquid Glass** wellness cockpit—translucent layered surfaces, crisp 1dp luminous hairline borders, subtle radial emerald atmospheric glow, and tactile circular gauges without neon clutter.
- **Color Palette**:
  - Background / Canvas: `#070B09` (Primary), `#0E1511` (Secondary)
  - Translucent Glass Surface: `#18231D` (with layered alpha and subtle top-to-bottom specular highlight)
  - Primary Emerald: `#39D99A` | Mint Accent: `#9AF0C5`
  - Text: `#F5F8F6` (Primary), `#A1ADA5` (Secondary)
  - Semantic States: `#F4BD61` (Warning / Aggressive Rate Flag), `#FF7777` (Danger / Destructive Action)
  - Light theme palette derived cleanly for optional switching in Settings.
- **Typography & Hierarchy**:
  - Bundled local Google Fonts (`Outfit` for expressive display headers and numeric readouts, `Plus Jakarta Sans` for clean UI body copy, `JetBrains Mono` for timers and tabular nutrition/metric figures).
- **Design System Components**:
  - `GlassCard`, `GlassButton`, `GlassIconButton`, `GlassTopBar`, `GlassBottomBar` (floating pill dock respecting `WindowInsets.navigationBars`), `GlassBottomSheet`, `GlassDialog`, `ProgressRing`, `WaterProgress`, `AnimatedCounter`, `ChartCard`, `EmptyState`, `ErrorState`, and `FormField`.
  - Minimum `48dp` interactive touch targets, dynamic font scaling support, reduced-motion checks, and meaningful haptic feedback on key log completions.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1 — Local-First Room Database vs. Cloud Backend**
  - *Chosen Approach*: Single-source-of-truth Room database with normalized tables, Kotlin Coroutines/Flow reactive queries, and DataStore for user settings/onboarding state.
  - *Why*: Matches your explicit preference for offline-only persistence, guarantees instant responsiveness with zero network latency or login friction, and cleanly supports future sync metadata columns.
  - *Alternatives Considered*: Firebase Firestore or Supabase—deferred until a later cloud-sync phase.
- **Decision 2 — Lightweight Manual DI (`AppContainer`) vs. Hilt**
  - *Chosen Approach*: Structured Clean Architecture (`domain` / `data` / `ui`) wired through a centralized `AppContainer` and typed `ViewModelProvider.Factory` helpers.
  - *Why*: Keeps strict separation of concerns and unit-testability without introducing Hilt KSP compatibility risk against the template's AGP 9.1 / Kotlin 2.4 toolchain.
  - *Alternatives Considered*: Hilt—easy to migrate to later if multi-module build grows.
- **Decision 3 — Pure Kotlin Fitness Calculation & Safety Engine**
  - *Chosen Approach*: Deterministic, unit-tested domain functions for BMI, Mifflin-St Jeor BMR, TDEE, safe calorie/protein bounds, hydration estimates, and unit conversions.
  - *Why*: Guarantees safety floors (preventing extreme deficits or under-18/pregnancy weight-loss plans), flags aggressive rates with safer alternatives, and ensures every calculated metric carries an `Estimated` label and formula explanation.
- **Decision 4 — Authentic Brand Asset Usage**
  - *Chosen Approach*: Import your uploaded glossy BELC Fitness emblem directly into drawable/mipmap resources (for adaptive launcher icon, splash badge, and auth/welcome branding) without redrawing or distorting it.
  - *Why*: Preserves exact brand fidelity as required.

---

## 4. Technical Architecture & Data Strategy

### Architecture & Component Diagram

```text
┌─────────────────────────────────────────────────────────────────────────┐
│                        Jetpack Compose UI Layer                         │
│  ┌───────────┐  ┌───────────┐  ┌───────────┐  ┌──────────┐  ┌─────────┐ │
│  │   Home    │  │  Fitness  │  │ Nutrition │  │ Journal  │  │ Profile │ │
│  │ Dashboard │  │ & Builder │  │  & Water  │  │ & Habits │  │ & Tools │ │
│  └─────┬─────┘  └─────┬─────┘  └─────┬─────┘  └────┬─────┘  └────┬────┘ │
│        └──────────────┴──────────────┴─────────────┴─────────────┘      │
│                     Shared Liquid-Glass Design System                   │
│       (Navigation Compose Type-Safe Routes + Tab Back-Stack State)      │
└────────────────────────────────────┬────────────────────────────────────┘
                                     │ StateFlow / Events
┌────────────────────────────────────▼────────────────────────────────────┐
│                       ViewModel & Domain Layer                          │
│  ┌──────────────────────┐  ┌─────────────────────┐  ┌────────────────┐  │
│  │ Feature ViewModels   │  │ Fitness & Safety    │  │ Habit Streak & │  │
│  │ (Immutable UiState)  │  │ Calculation Engine  │  │ Analytics Calc │  │
│  └──────────┬───────────┘  └─────────────────────┘  └────────────────┘  │
└─────────────┼───────────────────────────────────────────────────────────┘
              │ Repository Interfaces
┌─────────────▼───────────────────────────────────────────────────────────┐
│                         Local Data Layer                                │
│  ┌────────────────────────────────────┐  ┌───────────────────────────┐  │
│  │         Room SQLite Database       │  │   DataStore Preferences   │  │
│  │  (User Profile, Logs, Library,     │  │  (Theme, Units, Privacy,  │  │
│  │   Templates, Journal, Tasks, Goals)│  │   Onboarding, Reminders)  │  │
│  └────────────────────────────────────┘  └───────────────────────────┘  │
│  ┌────────────────────────────────────┐  ┌───────────────────────────┐  │
│  │   Local JSON/CSV Export Service    │  │  Notification Scheduler   │  │
│  │  (FileProvider / Share Intent)     │  │  (WorkManager Reminders)  │  │
│  └────────────────────────────────────┘  └───────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────────┘
```

### Data Model & State

- **Normalized Metric Storage**: Weights (`kg`), heights (`cm`), body measurements (`cm`), water (`ml`), and distances (`km`) are stored in canonical metric units and formatted on display according to the user's Metric/Imperial preference.
- **Core Room Entities**:
  - `UserProfileEntity`: Profile details, birth date, optional gender, activity level, fitness goal, dietary preferences, allergies, safety flags (under-18 / pregnancy), and timestamps.
  - `WeightLogEntity` & `BodyMeasurementEntity`: Dated weight entries, notes, and optional circumference measurements (waist, hips, chest, arm, thigh, neck, custom).
  - `WaterLogEntity`: Timestamped hydration entries with cup label and volume (`ml`).
  - `FoodItemEntity` & `MealLogEntity`: Curated local foods, user custom foods, favorites, allergen tags, meal category (Breakfast/Lunch/Dinner/Snack/Custom), quantity, and macros.
  - `ExerciseEntity`, `WorkoutTemplateEntity`, & `WorkoutSessionEntity`: Built-in + custom exercises, ordered routine templates, live/logged workout durations, intensity, RPE, and clearly labeled estimated energy.
  - `SleepLogEntity` & `ActivityLogEntity`: Manual sleep bed/wake/quality logs and manual step/activity logs with explicit data source labels.
  - `JournalEntryEntity`, `HabitEntity`, `HabitCompletionEntity`, `TaskEntity`, & `GoalEntity`: Mood/gratitude reflections, habit schedules with date-keyed completions, planner tasks with priorities/deadlines, and weight or non-weight goals.
  - `AchievementEntity`: Unlocked personal milestones derived dynamically from verified user logs.

### Interactive Component & State Mapping

- **Dashboard Quick Actions & Date Switcher**: Selecting any date or toggling Daily/Weekly updates the active date filter in `HomeViewModel`, recomputing aggregated flows from Room; tapping any quick-action chip opens a `GlassBottomSheet` logger that validates input and persists immediately.
- **Live Workout Runner**: Managing `WorkoutRunnerState` (`Idle`, `Running`, `Paused`, `Resting`, `Summary`) with coroutine ticker jobs for elapsed and rest countdown timers, persisting completed sets and duration into `WorkoutSessionEntity` on finish.
- **Nutrition & Water Gauges**: Tapping quick-add water cups or custom amounts inserts into `WaterLogEntity`, animating the liquid level inside `WaterProgress` with haptic feedback and updating remaining daily target.
- **Export & Safety Controls**: Profile Data Export serializes all Room tables into structured JSON or CSV via Android `ShareSheet` / SAF without broad storage permissions; Calculation Details sheet dynamically displays exact Mifflin-St Jeor / TDEE formulas or safety-block explanations when under-18 or pregnancy flags are active.
