# 📱 Mobile Task Manager – Assignment 11: Networking & REST API

This repository contains the implementation for **Assignment 11** of the Task Manager App project.

## 🎯 Assignment Goal

The primary objective of this assignment is to replace the local **Room database** persistence layer with a remote **REST API** integration. The app now communicates with a cloud backend to perform CRUD operations asynchronously using **Retrofit** and **Moshi**. Additionally, the UI has been polished with a new theming system (Light/Dark mode) and a refactored adapter for stable interactions.

## 🚀 New Features & Changes

### 🌐 Networking & Data Layer
* **Retrofit + Moshi Integration:**
    * Replaced `TaskDao` with `TaskApiService` interface defining HTTP methods (`GET`, `POST`, `PUT`, `DELETE`).
    * Implemented `RetrofitClient` as a singleton to manage the API connection.
    * Added a custom `LocalDateAdapter` to handle serialization/deserialization of Java `LocalDate` objects to JSON strings.
* **Cloud-Backed Persistence:**
    * Tasks are now stored remotely on **CrudCrud** (REST API).
    * App logic adapted to handle `String` IDs (MongoDB style `_id`) instead of auto-generated Integers.
    * Room database dependencies and code have been disabled/commented out in favor of network calls.

### 🎨 UI/UX Improvements
* **Blue Theme (Light & Dark Mode):**
    * Implemented a professional blue color palette.
    * Fully compatible with system-wide Dark Mode (colors adapt to pastel tones to reduce eye strain).
    * Improved text visibility on task items using `?attr/colorOnSurface`.
* **Visual Logic:**
    * Tasks marked as "Done" now decrease their opacity (50% alpha) instead of just changing color, improving readability in both themes.
    * Data Binding fixed to correctly handle boolean properties (`task.done`).

### ⚡ Advanced RecyclerView Adapter
* **Refactored `TaskAdapter`:**
    * Switched from `ListAdapter` to `RecyclerView.Adapter` to gain full control over the list state.
    * Enabled `setHasStableIds(true)` to fix visual glitches and item duplication during drag-and-drop actions.
    * **Restricted Drag & Drop:** Logic implemented to ensure tasks can strictly be moved *only* within their own category.

## 🛠 Technical Implementation Details

**`TaskViewModel.kt` (Asynchronous Logic):**
* Now uses Kotlin **Coroutines** (`viewModelScope.launch`) to perform network operations off the main thread.
* Handles API errors gracefully (logs errors without crashing the app).
* Manages the `_id` assignment from the server response upon task creation.

**`RetrofitClient.kt`:**
* Configured with `MoshiConverterFactory`.
* **Important:** Points to a specific CrudCrud endpoint (Key expires every 24h).

**`TaskListFragment.kt`:**
* Updated Swipe gestures to call API endpoints:
    * **Swipe Left:** Calls `DELETE /tasks/{id}`.
    * **Swipe Right:** Calls `PUT /tasks/{id}` to update status.
* **Clean Reordering:** The `onMove` logic updates the in-memory list instantly to prevent "ghost items" or scrolling bugs, although the order is not persisted in the API (API limitation).

## 🚧 Limitations

* **API Key Expiration:** The backend utilizes [CrudCrud](https://crudcrud.com), a free API service. **Endpoints expire after 24 hours.** To run the app, you may need to generate a new URL and update `RetrofitClient.kt`.
* **Order Persistence:** While Drag & Drop works perfectly in the UI, the custom order is **not saved** to the server because the basic API does not support a `position` field or batch reordering. The list resets to default sorting (Category + Date) on reload.

## 📦 Libraries Used

* **Retrofit 2:** Type-safe HTTP client.
* **Moshi:** JSON parsing library for Kotlin.
* **Navigation Component:** For fragment management.
* **ViewModel & LiveData:** For MVVM architecture.


> This assignment is part of the Mobile Development course at Universidad de Vigo.  
> See the course syllabus and lab instructions for more details.

✅ **Assignment 11 released**  