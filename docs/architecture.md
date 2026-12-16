# Cloud Mobile QA Automation Architecture

## 1. High-Level System Flow

```mermaid
flowchart LR
    DEV["Developer / VS Code (Local Source Only)"] -->|git push / PR| GH["GitHub Repository"]
    GH -->|workflow_dispatch or PR| GHA["GitHub Actions (ubuntu-latest)"]

    subgraph CloudBuild["Cloud Build Job (build-apks)"]
        JDK["Temurin JDK 17 + Android SDK"] --> GRADLE["Gradle 8.10.2"]
        GRADLE --> APP_APK["app-debug.apk (AUT)"]
        GRADLE --> TEST_APK["app-debug-androidTest.apk (Tests)"]
    end

    GHA --> CloudBuild
    CloudBuild -->|Artifact Handoff + OIDC / SA Auth| FTL["Firebase Test Lab (Spark Plan)"]

    subgraph CloudDevices["Virtual Android Device Matrix"]
        DEV1["MediumPhone.arm (API 34)"]
        DEV2["SmallPhone.arm (API 30 - Optional)"]
    end

    FTL --> CloudDevices
    CloudDevices -->|JUnit XML, Logcat, Video, Failure PNGs| GCS["Default GCS Results Storage"]
    GCS -->|scripts/run-cloud-tests.sh| PARSER["scripts/generate_test_report.py"]
    PARSER --> SUMMARY["GitHub Step Summary + test-summary.html + Artifacts"]
```

## 2. Logical Module Separation

Even within a single Gradle project (`:app`), the Application Under Test and QA Automation Framework are strictly decoupled:

1. **Module A — Application Under Test (`app/src/main/`):**
   - Contains 5 functional screens (`LoginActivity`, `RegistrationActivity`, `HomeActivity`, `ProfileActivity`, `SettingsActivity`), `MainActivity` session router, `ValidationUtils`, and `SessionManager`.
   - Zero test dependencies leak into `app/src/main/`.
2. **Module B — Instrumentation Automation Framework (`app/src/androidTest/`):**
   - **Base Layer (`BaseTest`):** Resets `SharedPreferences` (`qa_shoptrack_prefs`) before every test for deterministic test isolation, manages `Intents.init()`/`release()`, and binds `FailureScreenshotRule`.
   - **Page Object Model (`pages/`):** Encapsulates view IDs, `scrollTo()` + `replaceText()` + `closeSoftKeyboard()` interactions, and screen-level verifications.
   - **Utilities (`utils/`):** `TestData`, `TestAssertions` (including custom `TypeSafeMatcher` for password masking), `ScreenshotHelper` (UI Automator `UiDevice.takeScreenshot()`), and custom category annotations (`@SmokeTest`, `@NegativeTest`, `@RegressionTest`).
   - **Test Suites (`tests/`):** 36 JUnit 4 + Espresso/UI Automator test cases across 6 suites.

## 3. Why Espresso + UI Automator Instead of Appium for Cloud Device Labs

- Firebase Test Lab runs Android instrumentation APKs directly via `AndroidJUnitRunner` on cloud-hosted emulators/devices and does not expose a remote Appium WebDriver server endpoint.
- Espresso executes in-process and automatically synchronizes with the Android UI `Looper`, reducing synchronization flakiness without `Thread.sleep()`.
- UI Automator supplements Espresso for system-level operations (e.g., `UiDevice.pressBack()` and cross-window screenshot capture).

## 4. Cost Protection & 2027 Platform Lifecycle Plan

- **Spark Plan Guardrails:** Keeping the Firebase project strictly on Spark (no billing account linked) enforces up to **10 virtual device runs/day** and **5 physical device runs/day** (resetting 12:00 AM PST) with zero accidental charges. Pull requests only build APKs; Firebase Test Lab runs are triggered manually via `workflow_dispatch` and default to `@SmokeTest` on 1 virtual device (`MediumPhone.arm`, API 34).
- **2027 Developer Device Platform (DDP) Migration:** Google has announced Firebase Test Lab shutdown for **September 30, 2027**, transitioning to Google Cloud's **Developer Device Platform** (`gcloud beta device-run sessions submit instrumentation`, billed per minute via Cloud Billing). Because all `gcloud` flags are isolated in `scripts/run-cloud-tests.sh`, migrating later requires updating only that script.
