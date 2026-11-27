# Agriva — Integrated Farm Operations, Finance & AI Growth Management

**Agriva** is a native Android application built with **Kotlin** and **Jetpack Compose (Material 3)** for running integrated farms from a single unified workspace—covering financial ledgers, capital investments, poultry houses and flock batches, crop cycles, aquaculture ponds, feed mill operations, team personnel, task tracking, and internal salary payroll.

It includes a reactive **Poultry Feed Requirement Calculator** inside `AgrivaViewModel` (`PoultryFeedCalculator`) and **AI-powered Poultry & Fish Growth Estimation** powered by **Firebase AI Logic (`gemini-3.8-flash`)** protected by **Firebase App Check**.

---

## Table of Contents

- [Project Description & Key Features](#project-description--key-features)
- [Application Screenshots](#application-screenshots)
- [Tech Stack & Project Structure](#tech-stack--project-structure)
- [Software Requirements Specification (SRS)](#software-requirements-specification-srs)
  - [1. Introduction](#1-introduction)
  - [2. Overall Description](#2-overall-description)
  - [3. Functional & Non-Functional Requirements](#3-functional--non-functional-requirements)
  - [4. Detailed Use Case Specifications](#4-detailed-use-case-specifications)
- [UML Diagrams & System Flowcharts](#uml-diagrams--system-flowcharts)
  - [Use Case Diagram](#use-case-diagram)
  - [Class Diagram](#class-diagram)
  - [Activity Diagram](#activity-diagram)
  - [Sequence Diagram](#sequence-diagram)
  - [Flowcharts](#flowcharts)
  - [Component Diagram](#component-diagram)
  - [Deployment Diagram](#deployment-diagram)
- [Build, Configuration & Testing](#build-configuration--testing)

---

## Project Description & Key Features

- **Adaptive Material 3 Light UI**: Mobile-first bottom navigation bar (`< 840dp`) and expanded tablet/desktop persistent forest-green sidebar (`>= 840dp`) with edge-to-edge insets.
- **Dashboard & Multi-Scope Analytics**: Real-time KPI summaries (Total Income, Expenses, Net Position, Active Birds, Fish Ponds, Crops), smooth custom-drawn Canvas Income vs. Expenses trend chart, quick ledger entry, and `Farm` / `Personal` scope toggle.
- **Finance & Capital Investments**: Track income, expense, and capital investment records with composition donut chart, status toggles (`Posted` / `Draft`), category filtering, and spend progression tracking.
- **Poultry & Feed Requirement Calculator (`AgrivaViewModel`)**:
  - Calculates daily feed (`kg/day`), horizon total feed (`1d`, `7d`, `14d`, `30d`), `25 kg` and `50 kg` bags required, daily water demand (`L/day`), and crude protein specification across 5 growth stages (`Starter`, `Grower`, `Finisher`, `Pullet`, `Peak Layer`).
  - Supports syncing bird counts directly from the live flock or entering custom batch counts, and persisting estimates directly into Firestore `feedForecasts`.
- **AI Poultry & Fish Growth Estimation (`Firebase.ai`)**:
  - Uses Gemini (`gemini-3.8-flash`) with enforced JSON `Schema.obj(...)` structured output and a 60-second coroutine timeout.
  - Predicts current average weight (g), target harvest weight (g), days remaining to target, 14-day growth gain (%), projected FCR, daily ration guidance, and 3 operational farm actions from the Poultry Calculator card, Fishery AI card, or individual Batch/Pond detail drawers.
- **Crops, Fishery & Feed Mill**: Manage crop cycle progress (`Planted` -> `Growing` -> `Harvested`), pond growth sampling, raw ingredient restocking (`+50 kg`), feed formulations, mill production runs, forecasts, and store stock alerts.
- **Team, Tasks & Internal Payroll**: Assign tasks, track hours, validate staff submissions, perform bulk task onboarding, manage personnel status, and process/retry salary disbursements **internally** within Firestore (no external payment gateway dependency).
- **Zero-Trust Cloud Security**: Google Sign-In via Jetpack `CredentialManager`, Firestore rules isolating `/users/{userId}/**` exclusively to the authenticated owner, and Firebase App Check attestation (`DebugAppCheckProviderFactory` in debug / `RecaptchaAppCheckProviderFactory` in release).

---

## Application Screenshots

> Screenshots are stored in [`docs/screenshots/`](docs/screenshots/).

| Dashboard | Poultry Feed Calculator & AI Growth | Fishery & AI Estimator | Finance Ledger |
| :---: | :---: | :---: | :---: |
| ![Agriva Dashboard](docs/screenshots/dashboard.jpg) | ![Poultry Feed Calculator and AI Growth](docs/screenshots/poultry_calculator_ai.jpg) | ![Fishery and AI Estimator](docs/screenshots/fishery_ai.jpg) | ![Finance Ledger](docs/screenshots/finance_ledger.jpg) |

### Team Tasks Board (Desktop, Tablet & Mobile Adaptive Reference)

![Agriva Tasks Board](docs/screenshots/tasks_board.png)

---

## Tech Stack & Project Structure

| Layer | Technology |
| :--- | :--- |
| **Language & Concurrency** | Kotlin, Coroutines, StateFlow, Flow (`combine`, `flatMapLatest`) |
| **UI & Navigation** | Jetpack Compose, Material 3, Custom Canvas Charts, Navigation Compose |
| **Architecture** | MVVM (`AgrivaViewModel` -> `AgrivaUiState` -> `AgrivaFirestoreRepository` / `GrowthAiEstimator`) |
| **Authentication & Security** | Firebase Auth, Jetpack `CredentialManager` (`GetSignInWithGoogleOption`), Firebase App Check |
| **Cloud Database** | Cloud Firestore (`europe-west2`), zero-trust `firestore.rules` |
| **Generative AI** | Firebase AI Logic (`com.google.firebase.ai`), `gemini-3.8-flash` structured JSON schema |
| **Testing** | JUnit 4, Robolectric, Coroutines Test, Firebase Rules `node --test` |

```text
├── app/src/main/java/com/example/
│   ├── MainActivity.kt                        # Entry point, App Check init, Auth/Workspace routing
│   ├── auth/
│   │   ├── AppCheckInit.kt                    # Debug & reCAPTCHA App Check initialization
│   │   └── GoogleAuthHelper.kt                # Credential Manager Google Sign-In & Sign-Out
│   ├── data/
│   │   ├── config/AppSecrets.kt               # BuildConfig secret accessors
│   │   ├── local/
│   │   │   ├── AgrivaEntities.kt              # Domain/UI models & UserSession
│   │   │   ├── AgrivaDao.kt / AgrivaDatabase.kt / SessionPreferences.kt
│   │   └── remote/
│   │       ├── AgrivaFirestoreRepository.kt   # Firestore CRUD, snapshot listeners & workspace seeding
│   │       ├── FirestoreModels.kt             # @Keep Firestore DTOs + entity mappers
│   │       ├── FirestoreErrorHandler.kt       # Structured permission/network error mapping
│   │       └── GrowthAiEstimator.kt           # Firebase AI Logic Gemini structured growth estimator
│   └── ui/
│       ├── components/AgrivaComponents.kt     # Reusable M3 cards, KPIs, charts, sidebar & bottom nav
│       ├── screens/                           # Splash, Auth, Dashboard, Finance, Farm, FarmSheets, Team, Tasks, More
│       ├── state/
│       │   ├── AgrivaViewModel.kt             # Central reactive UI state, feed calc & AI state machine
│       │   ├── PoultryFeedCalculator.kt       # Pure feed, bag & water estimation utility
│       │   └── FormatUtils.kt                 # XAF/USD/EUR currency & number formatting
│       └── theme/                             # AgrivaTheme light ColorScheme, Typography, Shapes
├── docs/screenshots/                          # Application UI screenshots referenced by README
├── firebase-blueprint.json                    # Firestore schema blueprint
├── firestore.rules & firestore.test.js        # Zero-trust security rules & emulator test suite
└── app/src/test/java/com/example/             # Unit & Robolectric tests (incl. PoultryFeedCalculatorTest)
```

---

## Software Requirements Specification (SRS)

### 1. Introduction

#### 1.1 Purpose
This Software Requirements Specification (SRS) defines the functional, behavioral, architectural, and non-functional requirements for **Agriva**, an integrated Android farm operations, accounting, workforce, and AI advisory platform.

#### 1.2 Scope
Agriva enables farm owners and managers to monitor financial cash flow, track livestock/crops/aquaculture operations, compute poultry feed rations, generate AI-driven poultry and fish growth forecasts, and administer team tasks and internal payroll in real time across devices via Cloud Firestore.

#### 1.3 Definitions & Acronyms
- **XAF**: Central African CFA franc (default workspace currency; also supports `USD` and `EUR`).
- **CP**: Crude Protein percentage in feed formulations (e.g., 22% CP Starter, 19% CP Grower).
- **FCR**: Feed Conversion Ratio (feed weight consumed per unit of animal weight gain).
- **App Check**: Firebase App Check attestation verifying requests originate from authentic app builds.

---

### 2. Overall Description

#### 2.1 User Classes
1. **Farm Owner / Administrator**: Configures farm name and currency during onboarding, oversees financial ledgers and investments, processes internal payroll, validates staff tasks, and runs AI growth forecasts.
2. **Operations Manager / Agronomist**: Manages daily poultry batches and mortality logs, uses the Poultry Feed Calculator, logs crop/pond growth samples, restocks feed mill ingredients, and updates task progress.

#### 2.2 Operating Environment & Constraints
- **Target Platform**: Android (`minSdk = 24`, `targetSdk = 36`, `compileSdk = 36`).
- **UI Constraint**: Material Design 3 light theme (`AgrivaTheme(darkTheme = false)`), adaptive layouts for compact mobile (`< 840dp`) and expanded tablet/foldable (`>= 840dp`).
- **Payment Constraint**: All payroll and financial transactions are processed **internally** via Cloud Firestore records—no external payment APIs or third-party billing gateways are used.
- **AI Authentication Constraint**: Gemini calls execute through **Firebase AI Logic** attested by **Firebase App Check** (no hardcoded or `.env` Gemini API keys required).

---

### 3. Functional & Non-Functional Requirements

#### Functional Requirements
| ID | Requirement | Module |
| :--- | :--- | :--- |
| **FR-01** | Authenticate users exclusively via Google Sign-In (`CredentialManager`) and auto-seed starter farm collections on first sign-in. | `GoogleAuthHelper`, `AgrivaFirestoreRepository` |
| **FR-02** | Display live KPIs, Income vs. Expenses trend chart, and allow switching between `Farm` and `Personal` workspace scopes. | `DashboardScreen`, `AgrivaViewModel` |
| **FR-03** | Create, search, filter, and toggle status (`Posted`/`Draft`) on income/expense ledger entries and log investment spend progress. | `FinanceScreen`, `AgrivaFirestoreRepository` |
| **FR-04** | Manage poultry houses, batches, mortality logs, crop growth advances, fish pond samples, and feed mill stock/formulations. | `FarmScreen`, `FarmSheets` |
| **FR-05** | Calculate poultry daily feed (kg), horizon total (kg), 25 kg/50 kg bag counts, water (L/day), and save estimates to Feed Forecasts. | `PoultryFeedCalculator`, `AgrivaViewModel` |
| **FR-06** | Estimate poultry and fish growth trajectories (current/target weight, days left, 14-day gain %, FCR, ration note, 3 actions) via Gemini AI. | `GrowthAiEstimator`, `AgrivaViewModel` |
| **FR-07** | Create, filter, log hours, bulk-upload, and validate farm tasks; manage personnel status and internal salary payroll records. | `TeamScreen`, `TasksPanel` |
| **FR-08** | Enforce zero-trust owner-only Firestore rules across all `/users/{userId}/**` subcollections. | `firestore.rules` |

#### Non-Functional Requirements
| ID | Category | Specification |
| :--- | :--- | :--- |
| **NFR-01** | **Performance & Responsiveness** | Feed calculation runs synchronously in memory (`< 1 ms`); AI calls enforce a strict `60,000 ms` `withTimeout` guard with non-blocking loading sheets. |
| **NFR-02** | **Security** | App Check initializes in `MainActivity.onCreate()` before any Firebase call; all Firestore reads/writes verify `request.auth.uid == userId` and schema types. |
| **NFR-03** | **Usability & Accessibility** | Interactive touch targets meet `>= 44–48dp`, all controls include `contentDescription` / `testTag` semantics, and form errors are surfaced inline. |
| **NFR-04** | **Reliability** | Real-time Firestore `snapshots()` reactive streams recover cleanly via user-triggered `retrySync()`, preserving `CancellationException` propagation. |

---

### 4. Detailed Use Case Specifications

#### UC-01: Authenticate & Provision Farm Workspace
- **Primary Actor**: Farm Owner
- **Preconditions**: Device has network connectivity and a configured Google account.
- **Main Flow**:
  1. App launches `MainActivity` -> initializes Firebase App Check (`configureAppCheck`).
  2. Unauthenticated user sees `SplashScreen` and navigates to `AuthScreen` (`SIGN_IN` or `SIGN_UP`).
  3. On Sign-Up, user optionally sets Farm Name and Currency (`XAF`, `USD`, `EUR`).
  4. User taps `Continue with Google`; `GoogleAuthHelper` invokes `CredentialManager` (`GetSignInWithGoogleOption`) and signs into `Firebase.auth`.
  5. `AgrivaViewModel` calls `repository.ensureUserWorkspaceSeeded(...)` to verify/seed starter collections in Firestore.
  6. App navigates to `DashboardScreen`.
- **Alternative / Exception Flow**: If Google Sign-In is cancelled or unavailable (`NoCredentialException`), an inline error banner is displayed without crashing.
- **Postconditions**: User session is active and Firestore listeners emit live farm data.

#### UC-02: Monitor Farm KPIs & Switch Scope
- **Primary Actor**: Farm Owner / Operations Manager
- **Preconditions**: User is signed in (`UC-01`).
- **Main Flow**:
  1. `DashboardScreen` aggregates ledger totals, live flock counts, active ponds, and crop cycles from `AgrivaUiState`.
  2. User toggles between `Farm` and `Personal` scope chips.
  3. `AgrivaViewModel.setWorkspaceScope()` updates `scopeFlow`, dynamically recalculating net position KPIs.
- **Postconditions**: Dashboard KPIs reflect the selected scope immediately.

#### UC-03: Record Ledger Transaction & Manage Investments
- **Primary Actor**: Farm Owner
- **Preconditions**: User is on `DashboardScreen` or `FinanceScreen`.
- **Main Flow**:
  1. User opens the transaction creation sheet, selects `income` or `expense`, enters title, amount, and category, and taps `Save`.
  2. `AgrivaViewModel.addTransaction()` generates a reference code (`TX-2026-...`) and writes to `/users/{uid}/transactions`.
  3. User may tap any row to toggle `Posted` <-> `Draft` or open an Investment card to log `+10%` capital spend.
- **Exception Flow**: Empty fields or non-positive amounts display inline validation feedback.
- **Postconditions**: Firestore snapshot listener updates KPIs, composition donut chart, and ledger list.

#### UC-04: Manage Poultry Flocks & Log Mortality
- **Primary Actor**: Operations Manager
- **Preconditions**: User selects `Farm` -> `Poultry`.
- **Main Flow**:
  1. User taps `+ Add` to create a new `PoultryBatch` or `PoultryHouse`.
  2. Selecting an existing batch opens `BatchDetailDrawer`.
  3. User enters mortality count and taps `Log mortality`; repository decrements `liveBirds` and marks `Completed` if `liveBirds == 0`.
- **Postconditions**: Live bird totals update across `FarmScreen` and `DashboardScreen`.

#### UC-05: Calculate Poultry Feed Requirements & Save Forecast
- **Primary Actor**: Operations Manager
- **Preconditions**: User is on `Farm` -> `Poultry`.
- **Main Flow**:
  1. User enters a bird count (or taps `Use live flock`), enters flock age, chooses a `PoultryGrowthStage` (`Starter`, `Grower`, `Finisher`, `Pullet`, `Peak Layer`), and selects a horizon (`1d`, `7d`, `14d`, `30d`).
  2. `AgrivaViewModel.updatePoultryFeedCalculator()` runs `PoultryFeedCalculator.calculate(...)`.
  3. UI displays daily feed (kg), horizon total (kg), `25 kg` and `50 kg` bag counts, water intake (L/day), and crude protein ration spec.
  4. User taps `Save forecast`, triggering `AgrivaViewModel.saveCalculatorEstimateToForecast()` to persist the ration demand into Firestore `feedForecasts`.
- **Postconditions**: Saved forecast appears under `Feeding -> Forecasts`.

#### UC-06: Estimate Poultry & Fish Growth Using AI
- **Primary Actor**: Farm Owner / Operations Manager
- **Preconditions**: User is signed in and App Check is initialized.
- **Main Flow**:
  1. User initiates AI estimation from:
     - `PoultryFeedCalculatorCard` (`AI growth` button),
     - `FishGrowthAiCard` (`Estimate fish growth (AI)` button after choosing pond/species/stock/weight/target), or
     - `BatchDetailDrawer` / `PondDetailDrawer` (`AI batch/fish growth estimate`).
  2. `AgrivaViewModel` sets `growthAiState = GrowthAiState.Loading` and opens `GrowthAiResultBottomSheet`.
  3. `GrowthAiEstimator` calls `Firebase.ai.generativeModel("gemini-3.8-flash")` with structured JSON `Schema.obj(...)` inside `withTimeout(60_000L)`.
  4. Response JSON is parsed into `GrowthAiEstimate` and emitted as `GrowthAiState.Success`.
  5. Sheet displays summary, current vs. harvest weight (g), days to target, 14-day growth %, FCR, daily ration guidance, and 3 farm actions.
- **Alternative / Exception Flow**: Network errors or 60s timeout emit `GrowthAiState.Error` with a `Retry` button re-invoking the last estimation request.
- **Postconditions**: User reviews actionable growth projections or dismisses the sheet (`clearGrowthAiState`).

#### UC-07: Track Crops, Fishery Samples & Feed Mill Operations
- **Primary Actor**: Operations Manager
- **Preconditions**: User navigates to `Farm` (`Crops`, `Fishery`, or `Feeding`).
- **Main Flow**:
  1. In `Crops`, user advances crop cycle progress (`+10%`) toward `Harvested`.
  2. In `Fishery`, user logs pond growth samples to increment cycle completion.
  3. In `Feeding`, user switches between `Ingredients` (tap to restock `+50 kg`), `Formulations`, `Production`, `Forecasts`, and `Feed store` (toggle `In stock` / `Low`).
- **Postconditions**: All changes persist in user-scoped Firestore subcollections.

#### UC-08: Manage Team Personnel, Tasks & Internal Payroll
- **Primary Actor**: Farm Owner
- **Preconditions**: User navigates to `Team` (`Personnel`, `Tasks`, or `Payroll`).
- **Main Flow**:
  1. Under `Personnel`, user adds team members or updates status (`Active`, `On leave`, `Suspended`) and worked hours.
  2. Under `Tasks`, user creates tasks, filters (`All`, `Mine`, `Overdue`, status tabs), logs hours, validates completed submissions, or bulk-uploads starter tasks.
  3. Under `Payroll`, user records monthly salary disbursements (`SAL-2026-...`) or retries `Failed` payouts—handled **internally** within Firestore without external payment APIs.
- **Postconditions**: Team productivity, open task KPIs, and payroll totals update in real time.

---

## UML Diagrams & System Flowcharts

### Use Case Diagram

```mermaid
flowchart LR
    Owner(["👤 Farm Owner"])
    Manager(["👤 Operations Manager"])

    subgraph Agriva["Agriva Android System"]
        UC1(["UC-01: Google Sign-In & Seed Workspace"])
        UC2(["UC-02: Monitor KPIs & Switch Scope"])
        UC3(["UC-03: Manage Ledger & Investments"])
        UC4(["UC-04: Manage Poultry Houses & Mortality"])
        UC5(["UC-05: Calculate Poultry Feed & Save Forecast"])
        UC6(["UC-06: Estimate Poultry & Fish Growth (AI)"])
        UC7(["UC-07: Track Crops, Ponds & Feed Mill"])
        UC8(["UC-08: Manage Team, Tasks & Internal Payroll"])
    end

    AuthSvc[["Firebase Auth + CredentialManager"]]
    FirestoreSvc[["Cloud Firestore"]]
    AiSvc[["Firebase AI Logic (Gemini 3.8 Flash)"]]

    Owner --> UC1
    Owner --> UC2
    Owner --> UC3
    Owner --> UC6
    Owner --> UC8

    Manager --> UC1
    Manager --> UC2
    Manager --> UC4
    Manager --> UC5
    Manager --> UC6
    Manager --> UC7
    Manager --> UC8

    UC5 -.->|"&lt;&lt;include&gt;&gt;"| UC7
    UC1 --> AuthSvc
    UC1 --> FirestoreSvc
    UC3 --> FirestoreSvc
    UC4 --> FirestoreSvc
    UC5 --> FirestoreSvc
    UC7 --> FirestoreSvc
    UC8 --> FirestoreSvc
    UC6 --> AiSvc
```

---

### Class Diagram

```mermaid
classDiagram
    class MainActivity {
        +onCreate(savedInstanceState: Bundle?)
    }

    class AgrivaViewModel {
        -repository: AgrivaFirestoreRepository
        -growthEstimator: GrowthAiEstimator
        -feedCalcInputFlow: MutableStateFlow
        -growthAiStateFlow: MutableStateFlow
        +uiState: StateFlow~AgrivaUiState~
        +calculatePoultryFeedRequirement(birdCount, stage, daysHorizon): PoultryFeedEstimate
        +updatePoultryFeedCalculator(birdCount, stage, daysHorizon)
        +saveCalculatorEstimateToForecast(unitLabel)
        +estimatePoultryGrowthWithAi(label, birdCount, stage, ageDays, observedWeight)
        +estimateFishGrowthWithAi(pondName, species, fishCount, progressPct, currentG, targetG)
        +addTransaction(kind, description, amountXaf, tag, group)
        +addPayroll(employeeName, amountXaf)
        +clearGrowthAiState()
    }

    class AgrivaUiState {
        +isLoaded: Boolean
        +errorMessage: String?
        +session: UserSession
        +workspaceScope: String
        +transactions: List~LedgerTransactionEntity~
        +investments: List~InvestmentEntity~
        +poultryHouses: List~PoultryHouseEntity~
        +poultryBatches: List~PoultryBatchEntity~
        +cropCycles: List~CropCycleEntity~
        +fishPonds: List~FishPondEntity~
        +feedForecasts: List~FeedForecastEntity~
        +tasks: List~TaskEntity~
        +payrollRecords: List~PayrollRecordEntity~
        +feedEstimate: PoultryFeedEstimate
        +growthAiState: GrowthAiState
        +liveBirdsCount: Int
        +totalIncomeXaf: Long
        +totalExpensesXaf: Long
    }

    class PoultryFeedCalculator {
        <<object>>
        +calculate(birdCount: Int, growthStage: PoultryGrowthStage, daysHorizon: Int): PoultryFeedEstimate
    }

    class PoultryGrowthStage {
        <<enumeration>>
        STARTER
        GROWER
        FINISHER
        LAYER_PULLET
        LAYER_PEAK
        +gramsPerBirdPerDay: Int
        +crudeProteinPercent: Int
        +feedSpecLabel: String
    }

    class PoultryFeedEstimate {
        +birdCount: Int
        +growthStage: PoultryGrowthStage
        +daysHorizon: Int
        +dailyFeedKg: Double
        +horizonFeedKg: Double
        +bags25Kg: Int
        +bags50Kg: Int
        +dailyWaterLiters: Double
        +recommendedFeedSpec: String
    }

    class GrowthAiEstimator {
        -growthSchema: Schema
        -model: GenerativeModel
        +estimatePoultryGrowth(...): GrowthAiEstimate
        +estimateFishGrowth(...): GrowthAiEstimate
        -runStructuredEstimation(prompt, expectedCategory): GrowthAiEstimate
    }

    class GrowthAiState {
        <<sealed interface>>
        Idle
        Loading
        Success
        Error
    }

    class GrowthAiEstimate {
        +speciesCategory: String
        +summary: String
        +estimatedCurrentAvgWeightGrams: Int
        +projectedHarvestWeightGrams: Int
        +estimatedDaysToTarget: Int
        +expectedGrowthPercentNext14Days: Int
        +projectedFeedConversionRatio: Double
        +recommendedDailyRationNote: String
        +keyActions: List~String~
    }

    class AgrivaFirestoreRepository {
        -db: FirebaseFirestore
        -auth: FirebaseAuth
        +ensureUserWorkspaceSeeded(...): Result~Unit~
        +observeTransactions(uid): Flow~List~LedgerTransactionEntity~~
        +observePoultryBatches(uid): Flow~List~PoultryBatchEntity~~
        +observeFishPonds(uid): Flow~List~FishPondEntity~~
        +addFeedForecast(unitName, demandMeta): Result~Unit~
        +addPayroll(employeeName, refCode, amountXaf): Result~Unit~
    }

    MainActivity --> AgrivaViewModel : creates per uid
    AgrivaViewModel --> AgrivaUiState : emits StateFlow
    AgrivaViewModel --> AgrivaFirestoreRepository : observes & writes
    AgrivaViewModel --> PoultryFeedCalculator : delegates calculation
    AgrivaViewModel --> GrowthAiEstimator : invokes Gemini AI
    PoultryFeedCalculator --> PoultryGrowthStage : uses
    PoultryFeedCalculator --> PoultryFeedEstimate : returns
    AgrivaUiState *-- PoultryFeedEstimate
    AgrivaUiState *-- GrowthAiState
    GrowthAiEstimator --> GrowthAiEstimate : returns
    GrowthAiState ..> GrowthAiEstimate : holds in Success
```

---

### Activity Diagram

#### Poultry Feed Calculation & AI Growth Forecast Activity

```mermaid
flowchart TD
    Start([User opens Farm -> Poultry]) --> InputBirds[Enter bird count or tap 'Use live flock']
    InputBirds --> PickStage[Select PoultryGrowthStage & Days Horizon]
    PickStage --> Calc[AgrivaViewModel calls PoultryFeedCalculator.calculate]
    Calc --> DisplayCalc[Display daily kg, horizon total, 25kg/50kg bags & water L/day]
    DisplayCalc --> Choice{User Action?}

    Choice -->|Save forecast| SaveFS[Write demand forecast to Firestore feedForecasts]
    SaveFS --> DoneSave([Show 'Saved to Feeding -> Forecasts' confirmation])

    Choice -->|AI growth| EmitLoad[Set GrowthAiState.Loading & open GrowthAiResultBottomSheet]
    EmitLoad --> CallAI[GrowthAiEstimator calls Firebase.ai gemini-3.8-flash with 60s timeout]
    CallAI --> AiOutcome{Response Valid?}

    AiOutcome -->|Yes| ParseJSON[Parse structured JSON into GrowthAiEstimate]
    ParseJSON --> EmitSuccess[Set GrowthAiState.Success & render FCR, weights, ration & 3 actions]
    EmitSuccess --> EndNode([User taps Done])

    AiOutcome -->|Timeout / Error| EmitErr[Set GrowthAiState.Error with message]
    EmitErr --> RetryDecision{Tap Retry?}
    RetryDecision -->|Yes| EmitLoad
    RetryDecision -->|Close| EndNode
```

---

### Sequence Diagram

#### End-to-End Feed Calculation & AI Growth Estimation Sequence

```mermaid
sequenceDiagram
    autonumber
    actor Farmer
    participant Activity as MainActivity
    participant AppCheck as AppCheckInit
    participant UI as FarmScreen / FarmSheets
    participant VM as AgrivaViewModel
    participant Calc as PoultryFeedCalculator
    participant AI as GrowthAiEstimator
    participant Gemini as Firebase AI (gemini-3.8-flash)
    participant Repo as AgrivaFirestoreRepository

    Activity->>AppCheck: configureAppCheck(context, intent)
    AppCheck-->>Activity: Debug / reCAPTCHA provider ready

    Farmer->>UI: Adjust birds (1840), stage (GROWER), horizon (7d)
    UI->>VM: updatePoultryFeedCalculator(1840, GROWER, 7)
    VM->>Calc: calculate(1840, GROWER, 7)
    Calc-->>VM: PoultryFeedEstimate(174.8 kg/d, 25x50kg bags)
    VM-->>UI: Emit updated AgrivaUiState.feedEstimate

    opt Save Forecast
        Farmer->>UI: Tap "Save forecast"
        UI->>VM: saveCalculatorEstimateToForecast("Poultry · Grower Plan")
        VM->>Repo: addFeedForecast(unitName, demandMeta)
        Repo-->>VM: Result.success
    end

    Farmer->>UI: Tap "AI growth" (or "Estimate fish growth (AI)")
    UI->>VM: estimatePoultryGrowthWithAi(...) / estimateFishGrowthWithAi(...)
    VM-->>UI: GrowthAiState.Loading (opens bottom sheet)
    VM->>AI: estimatePoultryGrowth(...) / estimateFishGrowth(...)
    AI->>Gemini: generateContent(prompt, responseSchema=growthSchema) [App Check attached]
    Gemini-->>AI: Structured JSON response
    AI-->>VM: GrowthAiEstimate(weights, daysToTarget, FCR, rationNote, keyActions)
    VM-->>UI: GrowthAiState.Success -> Render metrics & actions
```

---

### Flowcharts

#### 1. Authentication, App Check & Workspace Initialization Flowchart

```mermaid
flowchart TD
    A([App Launch: MainActivity.onCreate]) --> B[configureAppCheck(this, intent)]
    B --> C{BuildConfig.DEBUG?}
    C -->|Yes| D[Persist FIREBASE_APPCHECK_DEBUG_TOKEN synchronously via .commit & install DebugAppCheckProviderFactory]
    C -->|No| E[Load recaptcha_site_key & install RecaptchaAppCheckProviderFactory]
    D --> F[Render AgrivaTheme darkTheme = false]
    E --> F
    F --> G[attemptAutoSignIn via CredentialManager]
    G --> H{Firebase.auth.currentUser != null?}
    H -->|No| I[Show Splash -> AuthScreen Sign-In / Sign-Up]
    I --> J[User clicks Continue with Google]
    J --> K[CredentialManager GetSignInWithGoogleOption -> Firebase signInWithCredential]
    K --> H
    H -->|Yes| L[Instantiate AgrivaViewModel scoped to user.uid]
    L --> M[ensureUserWorkspaceSeeded in Cloud Firestore]
    M --> N[Observe real-time snapshot flows & render AgrivaWorkspaceShell]
```

#### 2. Internal Payroll & Ledger Settlement Flowchart

```mermaid
flowchart TD
    P1([User opens Team -> Payroll]) --> P2{Action?}
    P2 -->|Record salary| P3[Enter employee name & amount XAF]
    P3 --> P4[Validate non-blank name & amount > 0]
    P4 --> P5[Generate SAL-2026-XXXX code]
    P5 --> P6[Write PayrollRecord internally to Firestore /users/uid/payroll]
    P2 -->|Retry failed payout| P7[Update existing record status -> Processed in Firestore]
    P6 --> P8([Snapshot updates Paid/Pending KPIs — 0 external payment APIs])
    P7 --> P8
```

---

### Component Diagram

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (Jetpack Compose M3 - Light Theme)"]
        Screens["DashboardScreen · FinanceScreen · FarmScreen · TeamScreen · TasksPanel · AuthScreens"]
        Sheets["FarmSheets (Detail Drawers + GrowthAiResultBottomSheet)"]
        ThemeComps["AgrivaTheme · AgrivaComponents (Charts, KPI Cards, Sidebar, BottomNav)"]
    end

    subgraph State["State & Domain Layer"]
        VM["AgrivaViewModel (StateFlow&lt;AgrivaUiState&gt;)"]
        FeedCalc["PoultryFeedCalculator"]
    end

    subgraph Security["Auth & Attestation Layer"]
        AuthHelper["GoogleAuthHelper (CredentialManager)"]
        AppCheck["AppCheckInit"]
    end

    subgraph Data["Data & AI Integration Layer"]
        Repo["AgrivaFirestoreRepository"]
        Models["FirestoreModels & FirestoreErrorHandler"]
        AiEst["GrowthAiEstimator"]
    end

    subgraph Cloud["Firebase & Google Cloud Services"]
        FBAuth["Firebase Authentication"]
        FBAppCheck["Firebase App Check"]
        Firestore["Cloud Firestore (europe-west2)"]
        AILogic["Firebase AI Logic (gemini-3.8-flash)"]
    end

    Screens --> VM
    Sheets --> VM
    Screens --> ThemeComps
    VM --> FeedCalc
    VM --> Repo
    VM --> AiEst
    Repo --> Models
    Screens --> AuthHelper
    AppCheck --> FBAppCheck
    AuthHelper --> FBAuth
    Repo --> Firestore
    AiEst --> AILogic
    FBAppCheck -. attests .-> Firestore
    FBAppCheck -. attests .-> AILogic
```

---

### Deployment Diagram

```mermaid
flowchart LR
    subgraph AndroidDevice["📱 Android Device (minSdk 24 · targetSdk 36)"]
        subgraph APK["APK: com.aistudio.agriva.mfoukm"]
            ComposeApp["Jetpack Compose UI + AgrivaViewModel + PoultryFeedCalculator"]
            PlayServices["Play Services Credential Manager"]
            AppCheckSDK["Firebase App Check SDK (Debug / reCAPTCHA)"]
            FirestoreSDK["Firebase Firestore SDK"]
            AiSDK["Firebase AI Logic SDK"]
        end
    end

    subgraph GCP["☁️ Google Cloud / Firebase Project (gen-lang-client-0996184244)"]
        subgraph EuropeWest2["Region: europe-west2"]
            FirestoreDB[("Cloud Firestore DB\nai-studio-android-60938c30...\n+ firestore.rules")]
        end
        FirebaseAuth["Firebase Auth\n(Google IdP)"]
        AppCheckVerifier["Firebase App Check\nVerifier"]
        GeminiEndpoint["Firebase AI Logic Gateway\n(model: gemini-3.8-flash)"]
    end

    PlayServices <-->|"Google ID Token OAuth2"| FirebaseAuth
    AppCheckSDK -->|"Attestation Token"| AppCheckVerifier
    FirestoreSDK <-->|"TLS / Real-time gRPC Streams"| FirestoreDB
    AiSDK <-->|"TLS + App Check Header / Structured JSON"| GeminiEndpoint
```

---

## Build, Configuration & Testing

1. **Firebase & App Check**:
   - `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` configure Cloud Firestore (`ai-studio-android-60938c30-9aa3-4f03-b0e4-39fc55b46b94`) and App Check (`recaptcha_site_key`).
   - Debug builds require a registered `FIREBASE_APPCHECK_DEBUG_TOKEN` intent extra when running under Firebase App Check enforcement.
2. **Optional Third-Party Secrets**:
   - Configure `AGRIVA_WEATHER_API_KEY` via the **Secrets panel** (see `.env.example`). Gemini AI calls require **no** `GEMINI_API_KEY` thanks to Firebase AI Logic + App Check.
3. **Compile & Test Commands**:
   ```bash
   # Compile debug APK
   gradle :app:assembleDebug

   # Run PoultryFeedCalculator unit tests
   gradle :app:testDebugUnitTest --tests com.example.PoultryFeedCalculatorTest

   # Run Firestore security rules tests (with Firebase Emulator)
   node --test firestore.test.js
   ```
