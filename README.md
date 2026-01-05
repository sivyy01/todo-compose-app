# ToDo List App (Android)

A modern Android ToDo application built with **Jetpack Compose** and **Clean Architecture** principles.  
The project is designed as a **production-ready portfolio app**, with a strong focus on architecture, state management, and UX quality.

---

## 📱 Features

- Create, edit, and delete tasks
- Task categories with color support
- Search tasks by title
- Filter tasks by category
- Swipe gestures to archive and restore tasks
- Undo actions using Snackbar
- Archived tasks screen
- Task reminders using WorkManager
- Runtime notification permissions (Android 13+)
- Overdue task highlighting
- Smooth swipe animations (Material3)

---

## 🧠 Architecture

The app follows **Clean Architecture** combined with **MVVM**.

UI (Jetpack Compose)
└── ViewModel (UiState + Events)
└── Domain (UseCases)
└── Data (Room, WorkManager)


### Key architectural decisions

- **Single source of truth** using UiState
- **Event-based ViewModel** architecture
- UI layer contains no business logic
- ViewModel does not depend on UI framework
- Reactive state handling with StateFlow and Flow `combine`

---

## 🛠 Tech Stack

- **Kotlin**
- **Jetpack Compose (Material3)**
- **Room**
- **Hilt (DI)**
- **Coroutines / Flow**
- **WorkManager**
- **AndroidX Navigation**
- **Runtime permissions (Android 13+)**

---

## 📷 Screenshots

_Add screenshots here (recommended):_

screenshots/
├── list.png
├── search.png
├── swipe.png
└── archive.png


## 📷 Screenshots

![Task List](screenshots/list.png)
![Search & Filter](screenshots/search_filter.png)
![Swipe to Archive](screenshots/swipe_archive.png)
![Archive](screenshots/archive.png)



👤 Author

Android Developer
Portfolio project for a Middle Android Developer position