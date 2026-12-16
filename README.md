# Cloud-Based Mobile QA Automation Framework (Android + Espresso + Firebase Test Lab + GitHub Actions)

[![Cloud Mobile QA CI](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-2088FF?logo=github-actions&logoColor=white)](.github/workflows/firebase-test-lab.yml)
[![Cloud Devices](https://img.shields.io/badge/Device%20Lab-Firebase%20Test%20Lab-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com/docs/test-lab)
[![Android Testing](https://img.shields.io/badge/Testing-Espresso%20%2B%20UI%20Automator-3DDC84?logo=android&logoColor=white)](https://developer.android.com/training/testing/espresso)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin%202.0-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)

---

## 1. Project Overview

**QA ShopTrack Mobile QA Automation** is an industry-style, 100% cloud-executed Android testing framework built with **Kotlin**, **AndroidX Espresso**, **AndroidX UI Automator**, **JUnit 4**, **GitHub Actions**, and **Firebase Test Lab**.

It pairs a 5-screen Material Android Sample Application Under Test (`QA ShopTrack`) with a modular Page Object Model (POM) automation suite containing **36 automated test cases** across functional, UI, negative, persistence, compatibility, and end-to-end regression categories—compiled and executed completely in the cloud without requiring local Android Studio, Android SDK, or Android Emulator installations.

---

## 2. Problem Statement

Local Android QA automation setups often require 15–30+ GB of disk space for Android Studio, SDK platforms, Gradle caches, and virtual emulator images—creating hardware bottlenecks for students, contributors, and lightweight CI workstations, while local "works on my machine" emulators fail to reflect clean cloud builds.

This project solves that problem by moving **100% of Android compilation and virtual device execution to cloud CI/CD**, keeping the local machine strictly for lightweight source editing (`< 100 KB`).

---

## 3. Objectives

- Build a realistic 5-screen Android sample app (`Login`, `Registration`, `Home Dashboard`, `User Profile`, `Settings`) decoupled from the QA test framework.
- Implement a clean, maintainable **Page Object Model (POM)** with **36 deterministic Espresso & UI Automator tests**.
- Compile `app-debug.apk` and `app-debug-androidTest.apk` automatically on **GitHub Actions** (`ubuntu-latest`).
- Execute instrumentation tests on **Firebase Test Lab** cloud virtual devices within **free Spark plan limits** (zero billing account required).
- Automatically collect JUnit XML reports, `logcat` logs, failure screenshots, and generate Markdown + HTML test summaries.

---

## 4. Architecture

```mermaid
flowchart LR
    DEV["Developer Workstation (VS Code Only, Zero Local SDK)"] -->|git push / PR| GH["GitHub Repository"]
    GH -->|pull_request or workflow_dispatch| GHA["GitHub Actions Runner (ubuntu-latest)"]

    subgraph CloudBuild["Job 1: build-apks"]
        JAVA["Temurin JDK 17 + Android SDK"] --> GRADLE["Gradle 8.10.2"]
        GRADLE --> APP["app-debug.apk (AUT)"]
        GRADLE --> TEST["app-debug-androidTest.apk (36 Tests)"]
    end

    GHA --> CloudBuild
    CloudBuild -->|Upload APKs + OIDC / SA Auth| FTL["Firebase Test Lab (Spark Plan)"]

    subgraph DeviceMatrix["Cloud Virtual Devices"]
        D1["MediumPhone.arm (Android API 34)"]
        D2["SmallPhone.arm (Android API 30 - Optional)"]
    end

    FTL --> DeviceMatrix
    DeviceMatrix -->|JUnit XML, Logcat, Video, Failure PNGs| GCS["Default Test Lab Results Storage"]
    GCS -->|scripts/run-cloud-tests.sh| RPT["scripts/generate_test_report.py"]
    RPT --> OUT["GitHub Step Summary + test-summary.html + Artifacts"]
```

For full architectural decisions (including Espresso vs. Appium rationale and the 2027 Developer Device Platform migration plan), see [docs/architecture.md](docs/architecture.md).

---

## 5. Technology Stack

| Layer | Technology | Purpose |
|---|---|---|
| **Application Under Test (AUT)** | Kotlin `2.0.21`, AndroidX, Material Components, ViewBinding | 5-screen Android app (`minSdk 24`, `targetSdk 35`) with `SharedPreferences` persistence. |
| **UI & System Automation** | AndroidX Espresso `3.6.1`, Espresso Intents, UI Automator `2.3.0` | Synchronized in-process UI testing, Intent verification, hardware Back press, failure screenshots. |
| **Test Runner & Structure** | JUnit `4.13.2`, AndroidJUnitRunner `1.6.2`, `ActivityScenario` | Deterministic test lifecycle, custom `@SmokeTest` / `@NegativeTest` / `@RegressionTest` filtering. |
| **Cloud Build & CI/CD** | GitHub Actions (`ubuntu-latest`), Temurin JDK 17, Gradle `8.10.2` | Builds both APKs in the cloud and publishes reports/artifacts. |
| **Cloud Device Execution** | Firebase Test Lab (`gcloud firebase test android run`) | Runs instrumentation APKs on cloud-hosted Android virtual devices. |
| **Reporting** | Firebase Test Lab XML/Logcat/Video + Python `generate_test_report.py` | Produces GitHub Step Summaries and standalone `test-summary.html`. |

---

## 6. Folder Structure

```text
mobile-qa-automation/
├── .github/
│   └── workflows/
│       └── firebase-test-lab.yml          # Cloud build + FTL execution + summary report CI
├── app/
│   ├── build.gradle.kts                   # App & instrumentation test dependencies + animationsDisabled
│   └── src/
│       ├── main/                          # MODULE A: Application Under Test (AUT)
│       │   ├── AndroidManifest.xml
│       │   ├── res/layout/                # Material XML layouts wrapped in ScrollView
│       │   └── java/com/qa/mobileapp/
│       │       ├── data/                  # SessionManager.kt, ValidationUtils.kt
│       │       ├── MainActivity.kt
│       │       ├── LoginActivity.kt
│       │       ├── RegistrationActivity.kt
│       │       ├── HomeActivity.kt
│       │       ├── ProfileActivity.kt
│       │       └── SettingsActivity.kt
│       └── androidTest/                   # MODULE B: QA Automation Framework
│           └── java/com/qa/mobileapp/
│               ├── base/BaseTest.kt       # State reset, Intents lifecycle, FailureScreenshotRule
│               ├── pages/                 # LoginPage, RegistrationPage, HomePage, ProfilePage, SettingsPage
│               ├── tests/                 # 6 test suites (36 total instrumentation test cases)
│               └── utils/                 # TestData, TestAssertions, ScreenshotHelper, TestAnnotations
├── docs/
│   ├── architecture.md                    # System design & 2027 DDP migration guide
│   ├── test-cases.md                      # Detailed catalog of all 36 test cases
│   └── bug-reports.md                     # Bug template + 5 clearly marked sample bug reports
├── scripts/
│   ├── run-cloud-tests.sh                 # Parameterized gcloud FTL execution & GCS artifact fetcher
│   └── generate_test_report.py            # JUnit XML parser -> summary.md & test-summary.html
├── gradle/wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
├── LICENSE
└── README.md
```

---

## 7. Testing Strategy

- **Test Isolation:** `BaseTest` clears `qa_shoptrack_prefs` (`SharedPreferences`) before each `@Test` while `SessionManager` ensures the default seeded QA account exists, preventing cross-test state pollution.
- **Zero Flaky `Thread.sleep()` Calls:** `animationsDisabled = true` in Gradle plus Espresso's built-in `Looper` synchronization eliminate hardcoded delays.
- **Failure Evidence:** `FailureScreenshotRule` (a JUnit `TestWatcher`) automatically captures a PNG via UI Automator `UiDevice.takeScreenshot()` and logs test boundaries to Logcat whenever a test fails.
- **Quota-Aware Suite Filtering:** Custom annotations (`@SmokeTest`, `@NegativeTest`, `@RegressionTest`) allow fast 6-test smoke checks or full 36-test regression runs via `--test-targets`.

---

## 8. Test Scenarios (36 Automated Tests)

| Suite | Count | Covered Scenarios |
|---|---|---|
| `LoginTests` | **10** | Valid login, invalid password, unregistered email, empty email, empty password, both empty, password masking (`TypeSafeMatcher`), error validation, Registration navigation, recovery after failure. |
| `RegistrationTests` | **7** | Valid registration + banner, existing email, invalid email format, empty fields, weak password, password mismatch, immediate login with new account. |
| `HomeTests` | **5** | Dashboard load & greeting, all UI elements visible, Profile & Settings navigation intents, logout flow, hardware Back navigation via UI Automator. |
| `ProfileTests` | **5** | Seeded profile load, edit name/phone/bio, save confirmation, required name validation, persistence across screen reopen & Dashboard `onResume()`. |
| `SettingsTests` | **4** | Default toggle states, toggle updates & persistence across reopen, reset to defaults, back navigation. |
| `RegressionTests` | **5** | End-to-end journeys: Registration → Login, Login → Dashboard, Dashboard → Profile → Dashboard sync, Dashboard → Settings → Relogin persistence, Logout & Relogin. |

Full test case IDs, preconditions, and expected results are documented in [docs/test-cases.md](docs/test-cases.md).

---

## 9. Firebase Test Lab Setup (Spark Plan — No Paid Resources)

1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/) and keep it strictly on the **Spark plan** (do **not** attach a billing account or upgrade to Blaze).
   - **Spark Quota:** Up to **10 virtual device runs/day** + **5 physical device runs/day** (resets daily at 12:00 AM PST).
2. In **Google Cloud Console** for the project, enable:
   - `testing.googleapis.com` (Cloud Testing API)
   - `toolresults.googleapis.com` (Cloud Tool Results API)
3. Create a Service Account for GitHub Actions:
   - For a dedicated Spark-only sandbox project using Test Lab's default results bucket, assign `roles/editor` (or use `roles/cloudtestservice.admin` + `roles/storage.objectAdmin` when specifying a custom `FTL_RESULTS_BUCKET`).
4. **Preferred Auth — Workload Identity Federation (WIF):** Bind GitHub OIDC (`https://token.actions.githubusercontent.com`) to your repository so no long-lived JSON keys exist.
5. **Lifecycle Notice:** Google has announced Firebase Test Lab shutdown on **September 30, 2027**, migrating to **Developer Device Platform (DDP)** (`gcloud beta device-run sessions submit instrumentation`). Keep `scripts/run-cloud-tests.sh` on `gcloud firebase test android run` while using the Spark tier, and swap only that script when migrating to DDP.

---

## 10. GitHub Actions Configuration

Add the following **Repository Secrets** under **Settings → Secrets and variables → Actions**:

| Secret | Required? | Description |
|---|---|---|
| `FIREBASE_PROJECT_ID` | **Yes** | Your Firebase / GCP Project ID. |
| `GCP_WIF_PROVIDER` | Preferred | Full Workload Identity Provider resource name. |
| `GCP_WIF_SERVICE_ACCOUNT` | Preferred | Service account email to impersonate via WIF. |
| `GCP_SA_KEY` | Fallback (if not using WIF) | Service account JSON key contents (never commit to Git). |
| `FTL_RESULTS_BUCKET` | Optional | Custom GCS bucket name; leave unset to use Test Lab's default bucket. |

---

## 11. Cloud Execution Instructions

1. Push code to your **public** GitHub repository (`main` branch).
2. Pull requests automatically trigger **`build-apks`** only (verifies compilation without consuming Spark device quota).
3. To run tests on Firebase Test Lab:
   - Open **GitHub → Actions → Cloud Mobile QA CI (Build & Firebase Test Lab)**.
   - Click **Run workflow** and select:
     - `run_firebase_test_lab`: `true`
     - `test_suite`: `smoke` (6 tests), `login` (10 tests), `regression` (5 tests), or `all` (36 tests)
     - `device_model`: `MediumPhone.arm` or `SmallPhone.arm`
     - `android_api_level`: `34`, `33`, or `30`
     - `extra_device_matrix`: `false` (1 virtual device) or `true` (adds `SmallPhone.arm` API 30)
4. Download `firebase-test-lab-results` from the workflow run artifacts to inspect `test-summary.html`, `summary.md`, JUnit XML files, `logcat`, `video.mp4`, and failure screenshots.

---

## 12. Sample Results (Illustrative Format)

> **Note:** The output below illustrates the format produced by `scripts/generate_test_report.py` after a Firebase Test Lab execution and is provided as a sample layout, not a live run claim.

```markdown
## Firebase Test Lab Execution Summary
- Status: PASSED
- Devices: MediumPhone.arm (Android API 34, en, portrait)
- Total: 6 | Passed: 6 | Failed: 0 | Skipped: 0
- Artifacts Collected: 1 XML report(s), 2 log file(s), 0 screenshot(s)
```

---

## 13. Bug Reporting

Standardized defect documentation and **5 clearly marked illustrative sample bug reports** are maintained in [docs/bug-reports.md](docs/bug-reports.md).

---

## 14. Known Limitations

- The sample app persists user records locally in `SharedPreferences` rather than calling a remote REST backend (keeping tests deterministic and offline-safe on virtual devices).
- Firebase Test Lab's free Spark plan caps executions at 10 virtual runs/day and is scheduled for shutdown on September 30, 2027.
- Cross-app system permission testing is minimal because `QA ShopTrack` avoids dangerous runtime permissions.

---

## 15. Future Improvements

- Migrate `scripts/run-cloud-tests.sh` to Google Cloud **Developer Device Platform (DDP)** (`gcloud beta device-run`) prior to the September 2027 sunset.
- Add Jetpack Compose UI tests alongside XML `ViewBinding` screens.
- Add unit tests (`app/src/test/`) for `ValidationUtils` and `SessionManager` with JaCoCo code coverage reporting in PR checks.
- Integrate Slack or GitHub PR comment notifications for failed regression matrices.
