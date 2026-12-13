# Architecture overview

The Android foundation currently supports adding food and viewing inventory.
Jetpack Compose displays the screens, a ViewModel coordinates form state and
saving, and Room persists food in SQLite on the device. The core flow works
without a network connection or a running Python backend.

```mermaid
flowchart LR
    User[User] --> UI[Compose screens]
    UI -->|Actions| VM[InventoryViewModel]
    VM -->|Insert and observe| DAO[Room DAO]
    DAO <--> DB[(SQLite on device)]
    VM -->|Observable state| UI
```

The [beginner’s guide to Android development](android-guide.md) walks through the source code,
explains the design choices, and includes worked examples for modifying it.

## Planned MVP behavior

Editing, consumption, deletion, optional food fields, duplicate warnings and
local expiry reminders remain future Android work. Reminders will need Android
scheduling and notification integration; there is no scheduler in the current
Android foundation. Cloud synchronization and authentication are later stages.

The separate FastAPI backend already supports food-management operations, but
there is no Android-to-backend connection yet. Its database and the phone's Room
database hold separate inventories.
