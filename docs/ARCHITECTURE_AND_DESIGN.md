# FixTrack — Architecture & Design System Specification

## 1. Executive Overview
FixTrack is a native Android maintenance management application built with **Kotlin**, **Jetpack Compose**, **Hilt Dependency Injection**, **Room Database**, and **DataStore Preferences**.

The application operates with strictly **TWO USER ROLES**:
1. `RESIDENT`: Submits maintenance requests, tracks repair progress, views details, cancels requests, and receives completion notifications.
2. `STAFF`: Pre-created maintenance technicians who access a shared workload portal to manage, update, and complete resident maintenance requests.

*There is NO separate Admin or Property Manager portal.*

---

## 2. Technical Stack & Architecture

FixTrack adheres to modern Android Architecture Components using the **MVVM (Model-View-ViewModel)** pattern:

```
┌────────────────────────────────────────────────────────┐
│                   UI Layer (Compose)                   │
│   ResidentHomeScreen, StaffDashboardScreen, etc.       │
└───────────────────────────┬────────────────────────────┘
                            │ StateFlow / UI Events
┌───────────────────────────▼────────────────────────────┐
│                    ViewModel Layer                     │
│   StaffDashboardViewModel, NewRequestViewModel, etc.   │
└───────────────────────────┬────────────────────────────┘
                            │ Reactive Coroutine Flows
┌───────────────────────────▼────────────────────────────┐
│                   Repository Layer                     │
│   UserRepository, MaintenanceRequestRepository, etc.   │
└───────────────────────────┬────────────────────────────┘
                            │ Room DAOs / DataStore
┌───────────────────────────▼────────────────────────────┐
│                     Database Layer                     │
│   Room Database (fixtrack_database.db) & Preferences   │
└────────────────────────────────────────────────────────┘
```

---

## 3. Design System & Theme

FixTrack uses a warm, modern **brown/beige design palette**:

* `Ivory` (`#FAF8F4`): Primary screen container background.
* `Espresso` (`#38251D`): Primary brand color, headers, primary buttons, active navigation indicators.
* `Mocha` (`#6B4E3D`): Secondary text, priority badges, category subheaders.
* `DarkText` (`#211914`): High-contrast primary body text.
* `MutedText` (`#7C6E65`): Secondary body text, timestamps, captions.
* `Beige` (`#F1E8DC`): Card background accent, chip containers.
* `Taupe` (`#D8C2AA`): Card borders, divider lines, status chips.

---

## 4. Room Database Schema & Migrations

Database Name: `fixtrack_database.db`  
Current Version: **`3`**

### Entities:
1. **`UserEntity`**:
   * `userId` (PK), `fullName`, `email`, `phoneNumber`, `passwordHash`, `role` (`"RESIDENT"` or `"STAFF"`), `propertyId`, `buildingId`, `floorId`, `apartmentId`, `createdAt`.
2. **`MaintenanceRequestEntity`**:
   * `requestId` (PK), `residentId` (FK -> UserEntity), `assignedStaffId` (FK -> UserEntity), `title`, `description`, `category`, `property`, `building`, `floor`, `apartment`, `priority`, `status`, `photoUri`, `completionNotes`, `repairSummary`, `completedAt`, `createdAt`, `updatedAt`.
3. **`NotificationEntity`**:
   * `notificationId` (PK), `recipientUserId` (FK -> UserEntity), `requestId` (FK -> MaintenanceRequestEntity), `title`, `message`, `type` (`"COMPLETION"`), `isRead`, `createdAt`.
4. **`PropertyEntity`**, **`BuildingEntity`**, **`FloorEntity`**, **`ApartmentEntity`**: Property structure hierarchy.

### Migrations:
* **`MIGRATION_1_2`**: Adds `role` column to `users` table and `assignedStaffId`, `completionNotes`, `repairSummary`, `completedAt` to `maintenance_requests` table with foreign key indices.
* **`MIGRATION_2_3`**: Adds `notifications` table and foreign key indices for resident completion alerts.
