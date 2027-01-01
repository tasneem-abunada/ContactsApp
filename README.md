# Contacts List App

An Android application built with Java and XML for managing contacts locally using **Room Database** and modern Android architecture (**MVVM** with Repository, ViewModel, and LiveData).

**Course:** Mobile App Development 1 (Final Project)  
**Instructor:** Ibrahim O. I. Kaware  
**Student:** Tasneem Mazen Abu Nada

## Features
- Dynamic contacts list using **RecyclerView** with custom-styled cards, circular avatars, and category badges.
- Switch between **Linear** and **Grid** layouts with the selected layout saved via **SharedPreferences**.
- **Details Activity** opened via an **Explicit Intent** passing the selected contact ID.
- **Implicit Intents** inside the details screen:
  - Call button (`ACTION_DIAL`)
  - Email button (`ACTION_SENDTO`)
- Full **CRUD** operations (Add, Edit, Delete) persisted permanently in **Room Database**.
- **Toast** feedback for key user actions (add, update, delete, layout switch).
- **Bonus features:**
  - Real-time search by name or phone number.
  - Swipe-to-delete using `ItemTouchHelper`.

## Architecture
- `data/` — Room `Contact` Entity, `ContactDao`, and singleton `ContactDatabase` (with pre-populated sample contacts).
- `repository/` — `ContactRepository` handling data access between ViewModel and Room.
- `viewmodel/` — `ContactViewModel` exposing `LiveData` to the UI.
- `adapter/` — `ContactAdapter` supporting both Linear and Grid item layouts.
- `utils/` — `PrefsManager` for persisting layout selection in `SharedPreferences`.

## Setup & Build Instructions
1. Clone the repository:
   ```bash
   git clone [https://github.com/tasneem-abunada/ContactsApp.git](https://github.com/tasneem-abunada/ContactsApp.git)
   ```
2. Open the project in **Android Studio**.
3. Wait for Gradle Sync to finish.
4. Build and run on an Android device or emulator (API 24+).

## APK Location
- The compiled APK is located directly in the root of this repository: `app-debug.apk`.

## Demo Video (8–10 minutes)
- Video Link: [Add Google Drive or YouTube Unlisted link here]
