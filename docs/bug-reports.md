# QA Bug Report Template & Sample Defect Reports

> **IMPORTANT DISCLAIMER:** All bug reports listed below are **SAMPLE / ILLUSTRATIVE BUG REPORTS** created to demonstrate industry-standard QA defect documentation practices. They are **not** real defects discovered from executing the current application build.

---

## Standard Bug Report Template

```text
Bug ID:
Title:
Environment:
Device:
Android Version:
Steps to Reproduce:
Expected Result:
Actual Result:
Severity:
Priority:
Status:
Screenshot:
```

---

## Illustrative Sample Bug Reports (For Portfolio Demonstration)

### Sample Bug #1
- **Bug ID:** `BUG-SAMPLE-001` *(Sample Report)*
- **Title:** Dashboard welcome greeting does not refresh after editing Full Name in Profile
- **Environment:** QA Build `v1.0.0` (Firebase Test Lab Instrumentation Run)
- **Device:** `MediumPhone.arm` (Virtual)
- **Android Version:** Android 14 (API 34)
- **Steps to Reproduce:**
  1. Launch the app and sign in with `qa.intern@example.com`.
  2. Tap **My Profile**.
  3. Change Full Name from `Arpit Raikwar` to `Arpit R. QA` and tap **Save Changes**.
  4. Tap **Back to Dashboard**.
- **Expected Result:** Dashboard displays `Welcome, Arpit R. QA`.
- **Actual Result:** Dashboard still displays stale `Welcome, Arpit Raikwar` until the app is restarted.
- **Severity:** Medium
- **Priority:** P2 (High)
- **Status:** Sample / Closed (Resolved via `onResume()` refresh in `HomeActivity`)
- **Screenshot:** `ftl-results/raw/.../qa_screenshots/FAIL_tcProf05_savedProfileChanges_persistAcrossScreenReopen.png` *(illustrative path)*

---

### Sample Bug #2
- **Bug ID:** `BUG-SAMPLE-002` *(Sample Report)*
- **Title:** Register button clipped below soft keyboard on small-screen virtual devices
- **Environment:** QA Build `v1.0.0` (Firebase Test Lab Compatibility Matrix)
- **Device:** `SmallPhone.arm` (Virtual)
- **Android Version:** Android 11 (API 30)
- **Steps to Reproduce:**
  1. Open Registration screen on a 4.7" virtual device.
  2. Tap the **Confirm Password** input field to open the soft keyboard.
  3. Attempt to tap **Register** without manually dismissing the keyboard.
- **Expected Result:** Form scrolls smoothly so the **Register** button remains reachable.
- **Actual Result:** `Register` button is hidden beneath the soft keyboard and Espresso raises `PerformException` (`not completely displayed`).
- **Severity:** High
- **Priority:** P1 (Critical)
- **Status:** Sample / Verified Fixed (Wrapped layouts in `ScrollView` + `scrollTo()`)
- **Screenshot:** `ftl-results/raw/.../qa_screenshots/FAIL_tcReg01_validRegistration.png` *(illustrative path)*

---

### Sample Bug #3
- **Bug ID:** `BUG-SAMPLE-003` *(Sample Report)*
- **Title:** Duplicate email check fails when email differs only by uppercase characters
- **Environment:** QA Build `v1.0.0`
- **Device:** `MediumPhone.arm` (Virtual)
- **Android Version:** Android 13 (API 33)
- **Steps to Reproduce:**
  1. Register an account with `qa.intern@example.com`.
  2. Navigate to Registration and submit `QA.Intern@example.com`.
- **Expected Result:** App rejects duplicate registration with `"An account with this email already exists"`.
- **Actual Result:** App treats uppercase variant as a new account and overwrites or duplicates user entry.
- **Severity:** High
- **Priority:** P2 (High)
- **Status:** Sample / Verified Fixed (Normalized email with `.trim().lowercase()`)
- **Screenshot:** `ftl-results/raw/.../qa_screenshots/FAIL_tcReg02_existingEmail.png` *(illustrative path)*

---

### Sample Bug #4
- **Bug ID:** `BUG-SAMPLE-004` *(Sample Report)*
- **Title:** Submitting Login with both fields empty only highlights Email error and ignores Password error
- **Environment:** QA Build `v1.0.0`
- **Device:** `MediumPhone.arm` (Virtual)
- **Android Version:** Android 14 (API 34)
- **Steps to Reproduce:**
  1. Launch Login screen with empty Email and Password fields.
  2. Tap **Sign In**.
- **Expected Result:** Both `"Email is required"` and `"Password is required"` inline validation messages appear simultaneously.
- **Actual Result:** Validation returns early on Email check, leaving the Password error hidden until a second tap.
- **Severity:** Low
- **Priority:** P3 (Normal)
- **Status:** Sample / Verified Fixed (Evaluates both fields before returning)
- **Screenshot:** `ftl-results/raw/.../qa_screenshots/FAIL_tcLogin06_bothFieldsEmpty.png` *(illustrative path)*

---

### Sample Bug #5
- **Bug ID:** `BUG-SAMPLE-005` *(Sample Report)*
- **Title:** Settings toggle labels desynchronize from switch state after tapping Reset to Defaults
- **Environment:** QA Build `v1.0.0`
- **Device:** `SmallPhone.arm` (Virtual)
- **Android Version:** Android 11 (API 30)
- **Steps to Reproduce:**
  1. Open Settings and disable **Push Notifications** and **Background Auto-Sync**.
  2. Tap **Reset to Defaults**.
  3. Inspect both the switch positions and descriptive state text below each toggle.
- **Expected Result:** Switches reset to default positions and text updates to `"Notifications: Enabled"` and `"Auto-Sync: On"`.
- **Actual Result:** Switches reset visually, but text labels still display `"Disabled"` / `"Off"`.
- **Severity:** Medium
- **Priority:** P3 (Normal)
- **Status:** Sample / Verified Fixed (`renderSettingsState()` invokes `updateStateLabels()`)
- **Screenshot:** `ftl-results/raw/.../qa_screenshots/FAIL_tcSet03_resetToDefaults.png` *(illustrative path)*
