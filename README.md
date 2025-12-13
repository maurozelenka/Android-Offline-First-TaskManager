# 📱 Mobile Task Manager – Assignment 12: Repository & WorkManager (Offline-First)

This repository contains the implementation for **Assignment 12** of the Task Manager App project, including the **Extra Points** extension for full Offline-First capability.

## 🎯 Assignment Goal

The primary objective of this assignment is to evolve the architecture from a simple REST client to a robust **Offline-First Application**. We have implemented the **Repository Pattern** to unify data sources and integrated **WorkManager** to handle background synchronization. The app now allows users to create, edit, and delete tasks without an active internet connection, synchronizing changes automatically when the network becomes available.

## 🚀 Key Features & Architecture Changes

### 🏗️ Repository Pattern (Single Source of Truth)
- **Unified Data Access:** The `TaskRepository` class now acts as the mediator between the **ViewModel**, the **Room Database** (Local), and the **REST API** (Remote).
- **Local-First Logic:** The UI always observes the local Room database using `LiveData`. This ensures instant UI updates and zero loading screens for the user, regardless of network latency.
- **Smart Refresh:** When the app opens, the Repository fetches fresh data from the API and silently updates the local database in the background.

### ☁️ Offline-First & WorkManager
**Deferred Synchronization:** Operations (Create, Update, Delete) are no longer blocking network calls.
    1. The action is applied immediately to the local database.
    2. The task is marked with a specific `SyncState`.
    3. A `WorkRequest` is enqueued to `WorkManager`.
**TaskSyncWorker:** A background worker (`TaskSyncWorker`) runs when the device has network connectivity. It scans the database for "dirty" tasks (pending changes) and pushes them to the Cloud API.
**Resilience:** The app is fully functional in Airplane Mode.

### 🔄 Sync State Machine
To track changes while offline, the `TaskEntity` now includes a `SyncState` enum:
 - **`SYNCED`**: Data matches the server.
 - **`PENDING_CREATE`**: Created locally, waiting to be sent to API.
 - **`PENDING_UPDATE`**: Modified locally, waiting to be updated on API.
 - **`PENDING_DELETE`**: Marked for deletion locally, waiting to be deleted on API.

## 🛠 Technical Implementation Details

**`TaskRepository.kt`:**
 - Injects `TaskDao`, `TaskApiService`, and `WorkManager`.
 - Handles the logic of "Write Local -> Schedule Sync".
 - Keeps local IDs stable while mapping remote IDs from the server.

**`TaskSyncWorker.kt`:**
 - Extends `CoroutineWorker` for asynchronous background work.
 - Queries the database for tasks with `SyncState != SYNCED`.
 - Executes the appropriate API call (`POST`, `PUT`, `DELETE`) based on the state.
 - Updates the local record to `SYNCED` upon success.

**`Converters.kt`:**
 - Updated to handle the conversion of the `SyncState` enum and `LocalDate` for Room storage.

**UI Updates:**
 - **MenuProvider:** Migrated deprecated `setHasOptionsMenu` to the new `MenuProvider` API in Fragments.
 - **Optimized Navigation:** Fixed navigation arguments passing `Task` objects and IDs safely.

## 🧪 How to Test (Offline Capability)

Since the API key expires, follow these steps to verify the architecture:

1.  **Update API Key:** Get a new URL from [CrudCrud](https://crudcrud.com) and update `RetrofitClient.kt`.
2.  **Initial Run:** Run the app with internet to download any existing data.
3.  **Go Offline:** Enable **Airplane Mode** on the emulator/device.
4.  **Perform Actions:** Create a task, edit another, and delete a third one.
    **Observation:** The UI updates **instantly**. The app does not crash.
5.  **Go Online:** Disable Airplane Mode.
6.  **Verify:** Wait a few seconds (WorkManager triggers). Check the CrudCrud web interface; your changes should appear there automatically.

## 🚧 Limitations

 - **API Key Expiration:** The backend utilizes CrudCrud, a free API service. **Endpoints expire after 24 hours.** You must update `RetrofitClient.kt` 
 - **Conflict Resolution:** The current sync logic follows a "Last Write Wins" approach locally. Complex server-side conflict resolution is outside the scope of this assignment.

## 📦 Libraries Used

 - **Android Jetpack WorkManager:** For reliable background processing.
 - **Room Database:** For local persistence.
 - **Retrofit 2 + Moshi:** For networking.
 - **Coroutines & Flow:** For asynchronous operations.
 - **Navigation Component:** For fragment management.
 - **ViewModel & LiveData:** For MVVM architecture.

> This assignment is part of the Mobile Development course at Universidad de Vigo.  
> See the course syllabus and lab instructions for more details.

✅ **Assignment 12 released**  