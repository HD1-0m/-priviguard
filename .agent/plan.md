# Project Plan

PriviGuard: A privacy-focused Android application.

## Project Brief

# Project Brief:
 PriviGuard

PriviGuard is a privacy-centric Android application designed to empower users with transparency and control over their
 device's sensitive data access. It simplifies the complex landscape of Android permissions into an intuitive, actionable dashboard.

### Features

1.  **Permission Audit Dashboard**: A centralized view that scans and lists installed applications categorized by their access to sensitive sensors
 (Camera, Microphone, Location, and Contacts).
2.  **Privacy Health Score**: An automated assessment tool that calculates a security
 score based on the number of "high-risk" permissions granted and provides suggestions to improve device privacy.
3.  **Quick
-Revoke Management**: Direct shortcuts to system app settings for every identified application, enabling users to revoke unnecessary permissions with minimal friction.

4.  **Privacy Best Practices Guide**: A curated set of tips and interactive checklists to help users configure system-level privacy
 settings (e.g., Advertising ID reset, Hidden sensors).

### High-Level Technical Stack
*   **Kotlin**:
 The core programming language for robust and expressive application logic.
*   **Jetpack Compose**: Modern toolkit for building a
 vibrant, Material Design 3 (M3) compliant user interface.
*   **Jetpack Navigation 3**: A state-
driven navigation framework to manage the app's flow and deep-linking.
*   **Compose Material Adaptive**: Essential library for ensuring
 the UI adapts gracefully to various form factors, including foldables and tablets.
*   **Kotlin Coroutines**: Handles
 asynchronous data scanning and system queries without blocking the UI thread.
*   **Jetpack DataStore**: Used for persisting
 user preferences and local privacy audit metadata.

## Implementation Steps

### Task_1_PermissionScanning_Logic: Implement the core logic to scan installed applications and identify sensitive permission usage (Camera, Microphone, Location, Contacts). Set up Jetpack DataStore for persisting privacy audit metadata and user preferences.
- **Status:** COMPLETED
- **Updates:** Implemented AppInfo data model to store app details and permissions. 
Created PermissionScanner to identify apps with Camera, Mic, Location, and Contacts access.
Set up Jetpack DataStore for persisting last scan time.
Added QUERY_ALL_PACKAGES permission to AndroidManifest.xml.
The data layer is ready for UI integration.
- **Acceptance Criteria:**
  - The app successfully retrieves a list of installed applications.
  - Permission usage for Camera, Mic, Location, and Contacts is correctly identified.
  - DataStore is initialized and can store/retrieve metadata.

### Task_2_Navigation_DashboardUI: Set up Jetpack Navigation 3 and build the Permission Audit Dashboard using Material Design 3. Ensure the UI is adaptive for different form factors using Compose Material Adaptive.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Navigation 3 is configured for screen transitions.
  - The Dashboard displays app lists categorized by sensitive permissions.
  - UI adapts to different screen sizes (e.g., tablet/foldable).
  - The implemented UI follows M3 guidelines and uses a vibrant color scheme.
- **StartTime:** 2026-05-24 21:07:13 IST

### Task_3_HealthScore_RevokeActions: Implement the Privacy Health Score calculation algorithm and integrate Quick-Revoke management by creating intents to system app settings.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Privacy Health Score is accurately calculated based on permission risks.
  - Clicking an app item provides a functional shortcut to its system settings.
  - Health Score is prominently displayed on the dashboard.

### Task_4_PrivacyGuide_Persistence: Develop the Privacy Best Practices Guide screen with interactive checklists. Refine the UI with vibrant colors and transitions, ensuring all state is persisted.
- **Status:** PENDING
- **Acceptance Criteria:**
  - The Privacy Best Practices screen is functional and lists relevant tips.
  - Checklist states are persisted across app restarts using DataStore.
  - The UI matches the energetic and vibrant design aesthetic required.

### Task_5_Theme_Icon_Verification: Create an adaptive app icon, implement full Edge-to-Edge display, and perform a final verification run. Confirm stability, M3 compliance, and requirement alignment.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Adaptive app icon is correctly implemented.
  - Full Edge-to-Edge display is functional across all screens.
  - The app builds successfully and does not crash.
  - Final verification confirms all features (Audit, Score, Revoke, Guide) meet user requirements.
  - All existing tests pass.

