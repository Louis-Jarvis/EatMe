# Architecture overview

The MVP keeps the inventory and reminder flow on the Android device. The user
works through a Jetpack Compose interface, which reads and updates the local
Room database. Android schedules and delivers expiry notifications. The core
flow works without a network connection.

```mermaid
flowchart LR
    User[User] --> UI[Android app<br/>Jetpack Compose]
    UI <--> DB[(Room database<br/>on device)]
    UI --> Scheduler[Android notification scheduler]
    Scheduler --> Notice[Expiry reminder<br/>device local]
    Notice --> User
```

The MVP has no backend dependency: inventory storage, expiry grouping, and
reminders stay on the device. Cloud synchronization is outside this architecture
overview and can be designed as a later stage.
