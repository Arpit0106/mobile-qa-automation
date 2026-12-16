# Automated Test Case Catalog (36 Test Cases)

All test cases live under `app/src/androidTest/java/com/qa/mobileapp/tests/` and execute on Firebase Test Lab virtual devices.

## 1. Login Tests (`LoginTests.kt`)

| Test ID | Method Name | Category | Precondition | Test Summary & Expected Result |
|---|---|---|---|---|
| TC_LOGIN_01 | `tcLogin01_validLogin_navigatesToHomeDashboard` | Smoke / Functional | Seeded user exists | Enter valid credentials, tap Sign In; verify `HomeActivity` launches with user's name and email. |
| TC_LOGIN_02 | `tcLogin02_invalidPassword_showsInvalidCredentialsError` | Negative | Seeded user exists | Enter valid email + wrong password; verify `"Invalid email or password"` displays. |
| TC_LOGIN_03 | `tcLogin03_unregisteredEmail_showsInvalidCredentialsError` | Negative | User not registered | Enter unregistered email; verify `"Invalid email or password"` displays. |
| TC_LOGIN_04 | `tcLogin04_emptyEmail_showsEmailRequiredError` | Negative | On Login screen | Leave email blank + enter password; verify `"Email is required"` displays. |
| TC_LOGIN_05 | `tcLogin05_emptyPassword_showsPasswordRequiredError` | Negative | On Login screen | Enter email + leave password blank; verify `"Password is required"` displays. |
| TC_LOGIN_06 | `tcLogin06_bothFieldsEmpty_showsBothRequiredFieldErrors` | Negative | On Login screen | Submit empty form; verify both `"Email is required"` and `"Password is required"` display. |
| TC_LOGIN_07 | `tcLogin07_passwordField_isMaskedByDefault` | UI | On Login screen | Enter password; assert `EditText` `inputType` uses password masking (`TYPE_TEXT_VARIATION_PASSWORD`). |
| TC_LOGIN_08 | `tcLogin08_errorMessage_matchesExactValidationContract` | Negative / UI | On Login screen | Submit invalid credentials; assert exact validation copy is visible. |
| TC_LOGIN_09 | `tcLogin09_createAccountButton_navigatesToRegistrationScreen` | Functional / UI | On Login screen | Tap `Create an Account`; verify `RegistrationActivity` launches via Espresso Intents. |
| TC_LOGIN_10 | `tcLogin10_repeatedLoginAttempt_succeedsAfterPriorFailure` | Functional / Recovery | Failed login shown | Fail login once, then enter valid credentials; verify errors clear and Dashboard opens. |

## 2. Registration Tests (`RegistrationTests.kt`)

| Test ID | Method Name | Category | Precondition | Test Summary & Expected Result |
|---|---|---|---|---|
| TC_REG_01 | `tcReg01_validRegistration_navigatesToLoginWithSuccessBanner` | Smoke / Functional | Unique email | Fill valid name, email, strong password, matching confirm; verify redirect to Login with success banner. |
| TC_REG_02 | `tcReg02_existingEmail_showsDuplicateEmailError` | Negative | Seeded user exists | Register with `qa.intern@example.com`; verify `"An account with this email already exists"`. |
| TC_REG_03 | `tcReg03_invalidEmailFormat_showsEmailValidationError` | Negative | On Registration | Enter malformed email (`invalid-email-at-domain`); verify `"Enter a valid email address"`. |
| TC_REG_04 | `tcReg04_emptyRequiredFields_showsAllRequiredFieldErrors` | Negative | On Registration | Submit empty form; verify name, email, and password required errors appear simultaneously. |
| TC_REG_05 | `tcReg05_weakPassword_showsPasswordStrengthError` | Negative | On Registration | Enter `"123"`; verify `"Password must be at least 8 characters with letters and numbers"`. |
| TC_REG_06 | `tcReg06_passwordMismatch_showsConfirmPasswordError` | Negative | On Registration | Enter non-matching confirm password; verify `"Passwords do not match"`. |
| TC_REG_07 | `tcReg07_successfulRegistration_allowsImmediateLogin` | Integration | On Registration | Register new user, then log in with those credentials; verify Dashboard displays new user. |

## 3. Home Dashboard Tests (`HomeTests.kt`)

| Test ID | Method Name | Category | Precondition | Test Summary & Expected Result |
|---|---|---|---|---|
| TC_HOME_01 | `tcHome01_dashboard_loadsSuccessfullyWithActiveUser` | Smoke / Functional | Authenticated session | Launch Dashboard; verify welcome banner shows `"Welcome, Arpit Raikwar"` and user email. |
| TC_HOME_02 | `tcHome02_dashboard_displaysAllExpectedUiElements` | UI | Authenticated session | Assert title, summary card, stats text, Profile, Settings, and Logout buttons are visible. |
| TC_HOME_03 | `tcHome03_navigationButtons_openProfileAndSettingsScreens` | Functional | Authenticated session | Navigate to Profile, return to Home, navigate to Settings; verify both Intents fired. |
| TC_HOME_04 | `tcHome04_logoutButton_clearsSessionAndReturnsToLogin` | Smoke / Functional | Authenticated session | Tap Log Out; verify Login screen loads and Intent targets `LoginActivity`. |
| TC_HOME_05 | `tcHome05_hardwareBackFromChildScreen_returnsToDashboard` | System / UI Automator | On Profile screen | Press system hardware Back via `UiDevice.pressBack()`; verify Dashboard is visible. |

## 4. Profile Tests (`ProfileTests.kt`)

| Test ID | Method Name | Category | Precondition | Test Summary & Expected Result |
|---|---|---|---|---|
| TC_PROF_01 | `tcProf01_profileScreen_displaysSeededUserInformation` | Functional | Authenticated session | Open Profile; verify seeded email, name, phone, and bio render accurately. |
| TC_PROF_02 | `tcProf02_editProfile_allowsUpdatingNamePhoneAndBio` | UI / Functional | On Profile screen | Edit name, phone, and bio inputs; verify updated text is reflected in fields. |
| TC_PROF_03 | `tcProf03_saveProfileChanges_displaysSuccessConfirmation` | Smoke / Functional | On Profile screen | Update fields and tap Save Changes; verify `"Profile updated successfully"` appears. |
| TC_PROF_04 | `tcProf04_emptyFullName_showsRequiredFieldError` | Negative | On Profile screen | Clear full name and tap Save; verify `"Full name is required"` displays. |
| TC_PROF_05 | `tcProf05_savedProfileChanges_persistAcrossScreenReopen` | Persistence | On Home / Profile | Save edits, return to Home (verify updated greeting), reopen Profile (verify persisted values). |

## 5. Settings Tests (`SettingsTests.kt`)

| Test ID | Method Name | Category | Precondition | Test Summary & Expected Result |
|---|---|---|---|---|
| TC_SET_01 | `tcSet01_settingsScreen_opensWithDefaultToggleStates` | UI | Authenticated session | Open Settings; verify Notifications (On), Dark Mode (Off), Auto-Sync (On) defaults. |
| TC_SET_02 | `tcSet02_toggleSwitches_updateLabelsAndPersistAcrossReopen` | Functional / Persistence | Authenticated session | Toggle all 3 switches, return to Home, reopen Settings; verify toggled states persisted. |
| TC_SET_03 | `tcSet03_resetToDefaults_restoresInitialToggleValues` | Functional | On Settings screen | Modify switches, tap Reset to Defaults; verify switches and state labels return to defaults. |
| TC_SET_04 | `tcSet04_backNavigation_returnsToHomeDashboard` | Smoke / Navigation | On Settings screen | Tap Back to Dashboard; verify Home screen and all elements are visible. |

## 6. End-to-End Regression Suite (`RegressionTests.kt`)

| Test ID | Method Name | Category | Precondition | User Journey Validated |
|---|---|---|---|---|
| TC_E2E_01 | `tcE2e01_registrationToLoginJourney_authenticatesNewAccount` | Regression | Clean app state | Login → Create Account → Register → Success Banner → Sign In → Home Dashboard. |
| TC_E2E_02 | `tcE2e02_loginToDashboardJourney_displaysPersonalizedWelcome` | Regression | Seeded user | Login → Verify Dashboard UI & Personalized Greeting. |
| TC_E2E_03 | `tcE2e03_dashboardToProfileJourney_reflectsUpdatedNameOnHome` | Regression | Seeded user | Login → Profile → Edit & Save → Back to Dashboard → Verify Updated Name. |
| TC_E2E_04 | `tcE2e04_dashboardToSettingsJourney_persistsPreferencesAcrossRelogin` | Regression | Seeded user | Login → Settings → Toggle Dark Mode → Back → Logout → Login Again → Verify Persisted Toggle. |
| TC_E2E_05 | `tcE2e05_logoutAndLoginAgainJourney_preservesUserAndSessionFlow` | Regression | Seeded user | Login → Update Profile → Logout → Relogin → Verify Updated Name Retained. |
