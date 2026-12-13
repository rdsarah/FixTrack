# FixTrack — Resident Portal Guide

## 1. Resident Login & Credentials
Residents can register a new account via the Register screen or log in using seeded demo credentials:

* **Demo Resident Account**:
  * **Email**: `demo.resident@fixtrack.com`
  * **Password**: `DemoPassword123!`
  * **Role**: `RESIDENT`
  * **Name**: Alex Morgan
  * **Unit**: Green Valley Apartments · Building A · Floor 1 · Unit A-101

---

## 2. Resident Screen Breakdown

### A. Home & Overview (`ResidentHomeScreen.kt`)
* Displays resident welcome header, unit information, and quick summary stat cards (`Submitted`, `In progress`, `Completed`).
* Prominent button: `+ Submit maintenance request`.
* Recent requests preview list.

### B. Request Submission (`CreateRequestScreen.kt`)
* Form fields: Issue title, detailed description, category, property, location type (Apartment vs. Common Area), priority, and optional photo attachment.
* Upon submission:
  * Request is validated.
  * Saved to Room DB with `residentId = loggedInUserId` and status = `"Submitted"`.
  * Automatically assigned to an eligible pre-created staff account.

### C. Request Details & Cancellation (`RequestDetailScreen.kt`)
* Displays request details, category, priority, location, and assigned staff info.
* **Active Requests**: Displays "Track request" primary button and "Cancel Request" / "Request Cancellation" button.
* **Cancelled Requests**:
  * Displays a clear `"🚫 Request Cancelled"` card with cancellation date.
  * Hides "Track request" and cancellation buttons.
  * Preserves the request in history for reference.

### D. Track Request Protection (`TrackRequestScreen.kt`)
* Active requests display step-by-step repair progress.
* Cancelled requests display a clear cancellation notice card, cancellation date, and buttons to view request details or return to requests list.

### E. Resident Alerts & Completion Notifications (`ResidentAlertsScreen.kt`)
* Displays persistent completion notifications generated when staff completes a repair.
* Notifications are delivered **only to the resident who submitted that specific request**.
* Includes unread badge indicator and allows marking notifications as read.
* Clicking a notification opens the request details in read-only mode showing completion notes and repair summary.
* **Idempotency**: Prevents duplicate completion notifications from being generated.
