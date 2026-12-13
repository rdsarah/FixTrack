# FixTrack — Testing & Verification Specification

## 1. Overview
The FixTrack codebase includes automated unit and integration tests covering database operations, data layer repositories, viewmodels, role authentication, shared staff workload visibility, and resident notification dispatch.

---

## 2. Test Execution Commands

### Run Unit Tests:
```bash
./gradlew test
```

### Build Debug APK:
```bash
./gradlew assembleDebug
```

---

## 3. Key Test Suites & Coverage

| Test File | Verification Scope |
| --- | --- |
| `EndToEndIntegrationTest.kt` | End-to-end flow: Resident request submission, shared staff visibility across Staff A & Staff B, status update propagation, completion notification delivery, user privacy, duplicate prevention |
| `Stage1DatabaseAndEntityTest.kt` | Entity default roles, database seeder idempotency, request status updates, completion details persistence |
| `UserRegistrationAndLoginTest.kt` | User registration, password hashing, credential validation, role mismatch rejection |
| `DashboardViewModelTest.kt` | Workload stats calculations, DAO query mapping |
| `RequestsAndDetailViewModelTest.kt` | Request filtering by status, cancellation status persistence, request detail retrieval |
| `NewRequestSubmissionTest.kt` | Request creation validation, apartment vs common area location handling |

---

## 4. Test Results Summary

* **Automated Unit Tests**: **34 passed, 0 skipped, 0 failed** (100% pass rate).
* **Android Compilation**: `assembleDebug` completed successfully.
