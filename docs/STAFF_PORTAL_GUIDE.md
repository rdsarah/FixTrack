# FixTrack — Maintenance Staff Portal Guide

## 1. Staff Pre-Created Credentials
Staff self-registration is intentionally disabled. Pre-created staff accounts are stored securely in Room DB with hashed passwords:

* **Primary Staff Account**:
  * **Email**: `staff@fixtrack.com`
  * **Password**: `StaffPassword123!`
  * **Role**: `STAFF`
  * **Name**: Alex Morgan

* **Secondary Staff Account**:
  * **Email**: `john.staff@fixtrack.com`
  * **Password**: `StaffPassword123!`
  * **Role**: `STAFF`
  * **Name**: John Doe

---

## 2. Shared Staff Portal Workload Architecture

All authenticated staff members access a **shared maintenance request workload**:
* Every request submitted by any resident appears for all logged-in staff members.
* Staff members are not isolated to viewing only tasks matching their staff ID.
* Status updates or completions performed by any staff member instantly update the shared Room database record and emit reactive updates to all staff screens.

---

## 3. Staff Screen Breakdown

### A. Dashboard (`StaffDashboardScreen.kt`)
* **Welcome Header**: Displays greeting for logged-in staff member ("Hello, Alex Morgan").
* **Workload Statistics Grid**: Calculates shared counts:
  * Total Assigned
  * Pending
  * In Progress
  * On Hold
  * Completed
* **Recent Activity Previews**: Displays the 3 most recently updated requests in the system.
* **Quick Access**: Button ("View all active tasks") to navigate to the active Tasks workload.

### B. Active Tasks (`StaffTasksScreen.kt`)
* Displays all active requests (`status NOT IN ('Completed', 'Cancelled')`).
* **Status Filter Chips**:
  * **All Active**
  * **Pending**
  * **In Progress**
  * **On Hold**
* Each task card displays Title, Request ID (`FT-XXXX`), Priority, Location, Category, and Submission Date.

### C. Completed History (`StaffTaskHistoryScreen.kt`)
* Displays all completed requests (`status == 'Completed'`) ordered newest first by completion date (`completedAt` / `updatedAt` DESC).
* Shows completion notes and repair summary preview for each item.

### D. Task Details & Status Update (`StaffTaskDetailScreen.kt`, `StaffUpdateStatusScreen.kt`, `StaffCompleteTaskScreen.kt`)
* **Active Tasks**: Staff can change status to `"In Progress"`, `"On Hold"`, or proceed to `"Completed"`.
* **Completing Tasks**: Staff enters completion notes and repair summary. Saving completes the request in Room DB, sets `completedAt`, moves it to History, and automatically dispatches a completion notification to the resident.
* **Completed Tasks**: Displayed in read-only mode with a `"🔒 Read-only · Completed Task Record"` banner.
