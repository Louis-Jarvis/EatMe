# A Beginner’s Guide to Android Development with EatMe

This is a guided tour of how the EatMe Android app is built.
Read it with the source code open beside you. It assumes Kotlin and Android are
new to you, and follows one concrete action: **add Milk, save it, and see it in
your inventory after reopening the app**.

By the end, you should be able to find the code responsible for a screen,
explain how food reaches the database, run the checks, and plan a change without
losing existing inventory. The worked examples are exercises: **they are not
features already implemented in the app**.

## What exists today

The Android app has two screens: Inventory and Add Food. You can enter a required
name and expiry date, save an item locally, and see food grouped by expiry. It
handles empty, loading and error states, and offers light and dark appearances.

Optional food fields, duplicate warnings, Food Details, editing, consumption,
deletion and reminders are still planned. The Python backend already has more
food-management operations, but the Android app does not call it. Running the
backend will not change the Android inventory. There is no cloud sync or account
system in this Android foundation.

The [architecture overview](architecture.md) gives the larger picture. The
[Android README](https://github.com/Louis-Jarvis/EatMe/blob/main/android/README.md)
has the initial setup instructions.

## A useful reading order

Source links below point to the `main` branch. In your editor, use the same
paths in your checkout to follow the implementation you are working on. Paths
in this guide start at the repository root unless a command says otherwise.

| Read | File | Question it answers |
| --- | --- | --- |
| 1 | [MainActivity.kt](https://github.com/Louis-Jarvis/EatMe/blob/main/android/app/src/main/java/com/eatme/app/MainActivity.kt) | How does the screen start? |
| 2 | [EatMeApp.kt](https://github.com/Louis-Jarvis/EatMe/blob/main/android/app/src/main/java/com/eatme/app/EatMeApp.kt) | What is displayed and how do screens connect? |
| 3 | [InventoryViewModel.kt](https://github.com/Louis-Jarvis/EatMe/blob/main/android/app/src/main/java/com/eatme/app/InventoryViewModel.kt) | Who owns the form, validates it and saves food? |
| 4 | [Food.kt](https://github.com/Louis-Jarvis/EatMe/blob/main/android/app/src/main/java/com/eatme/app/Food.kt) | What is stored and how is it queried? |
| 5 | [EatMeApplication.kt](https://github.com/Louis-Jarvis/EatMe/blob/main/android/app/src/main/java/com/eatme/app/EatMeApplication.kt) | Where is the database created? |
| 6 | [FoodTest.kt](https://github.com/Louis-Jarvis/EatMe/blob/main/android/app/src/test/java/com/eatme/app/FoodTest.kt) and [AddFoodLocalTest.kt](https://github.com/Louis-Jarvis/EatMe/blob/main/android/app/src/test/java/com/eatme/app/AddFoodLocalTest.kt) | What behavior do the local tests prove? |

The package `com.eatme.app` is the namespace shared by these Kotlin files.
An `import` lets a file refer to a class or function from another package using
its short name.

## The tools and their jobs

| Tool or term | Meaning in this project |
| --- | --- |
| Kotlin | The language used to write the app's behavior and UI. Files end in `.kt`. |
| Android SDK | The Android platform APIs and build tools used to compile the app. |
| JDK | Java Development Kit: the Java runtime and tools Gradle uses. This project documents JDK 17. |
| Jetpack Compose | Android's UI toolkit. Kotlin functions describe the screen for the current state. |
| Material 3 | The ready-made buttons, text fields, cards and themes used by the screens. |
| Room | A library that maps Kotlin objects and database operations to SQLite, the database stored on the phone. |
| Gradle | The build tool: downloads dependencies, compiles code, runs checks and packages the app. |
| Gradle wrapper | The checked-in `android/gradlew`, `gradlew.bat` and `gradle/wrapper/` files that select and download a fixed Gradle version. |
| KSP | Kotlin Symbol Processing. Room uses it during compilation to generate database implementation code. |
| APK | Android application package: the installable output of a build. |
| Emulator | A virtual Android device running on your computer. |
| CI | Continuous integration: GitHub Actions runs automated checks after relevant pushes and pull requests. |

`android/settings.gradle.kts` names the project and includes the `app` module.
A **module** is a buildable part of a Gradle project; this project currently has
one Android module. `android/build.gradle.kts` pins build-plugin versions.
`android/app/build.gradle.kts` selects the SDK versions and dependencies.
The `.kts` suffix means those build scripts also use Kotlin syntax.

The app compiles with SDK 36, targets Android API 36 behavior, and supports
Android API 26 and newer. These settings serve different jobs: `compileSdk`
chooses APIs available to the compiler, `targetSdk` declares the behavior level
the app targets, and `minSdk` sets the oldest supported device version.
Dependencies and build-plugin versions are pinned in the Gradle files; use
those files as the source of truth when rebuilding later.

## Kotlin syntax you will meet

Here is a shortened version of the actual food model:

```kotlin
data class Food(
    val id: Long = 0,
    val name: String,
    val expiryEpochDay: Long,
)
```

- `class` defines a type of object. `data class` also generates useful operations,
  such as value-based equality and `copy()`.
- `val` declares a reference that cannot be reassigned. `var` permits reassignment.
  A `val` does not automatically make the object it refers to immutable.
- `name: String` declares text; `Long` is a whole-number type. `id = 0` supplies a
  default value when the caller omits the argument.
- `Food(name = "Milk", expiryEpochDay = day)` uses named arguments to construct an
  object. Room assigns its database ID when it is inserted.
- `fun` declares a function. `private` limits where a declaration is accessible.
- `String?` means text or `null`. `null` means no value; it differs from the empty
  string `""`.
- `?.` accesses something only if its receiver is not null. `?:` supplies a
  fallback for null. For example, `date ?: LocalDate.now()` chooses today's date
  if no date has been selected.
- `{ ... }` can be a **lambda**, a function supplied as a value. In
  `onClick = { model.save() }`, the code runs when the button is clicked.
- `model::save` is a reference to the existing `save` function. It is another way
  to pass a callback. `it` is the implicit argument name in a single-argument
  lambda, such as `foods.map { it.name }`.
- `@Entity`, `@Database` and `@Composable` are **annotations**. Libraries and tools
  use them to interpret declarations. `@Entity` tells Room to map a class to a table.
- `by` delegates access to another object. The project's Compose state delegates
  let code read and write observable values without spelling out `.value` each time.
- An `enum class` defines a fixed list of choices, used here for expiry groups.
  A `companion object` holds functions callable through the enclosing class name,
  such as `ExpiryGroup.forFood(...)`.

You can understand the flow before mastering every keyword. Return to this list
when a particular line becomes relevant.

## Follow the app from launch to a saved food

If DAO and ViewModel are unfamiliar, start with the
[design explanations](#design-principles-with-their-tradeoffs), then return here
to follow one save through those components.

### 1. Android starts the activity

`android/app/src/main/AndroidManifest.xml` is Android's declaration of the app's
components. It names `EatMeApplication` and identifies `MainActivity` as the
launcher activity. An **Activity** is an Android-managed host for a UI.

`EatMeApplication` lives at the application level. Its `database` property uses
`by lazy`, so the database object is constructed on first access and reused
within that application instance. Room writes its persistent data to `eatme.db`.

`MainActivity.onCreate()` enables drawing to the screen edges, selects a light
or dark Material theme, and calls `setContent`. That starts Compose. Its
`viewModel()` call obtains an `InventoryViewModel` scoped to the activity;
Android's default factory supplies the application and saved-state handle.
Both screens share this ViewModel.

### 2. Compose renders state

A function marked `@Composable` contributes to the UI. `InventoryScreen` uses
`Scaffold` for the top bar and floating add button, `LazyColumn` for the scrolling
inventory, and `Card` for each food. `Modifier` arguments control layout,
including padding, size and keyboard insets. `dp` is Android's density-independent
layout unit.

Compose can rerun a composable when observed state changes; this is
**recomposition**. Describe the UI and forward user actions from composables.
Put database writes in an event handler such as `save()`. A write directly in a
composable body could run again when the UI recomposes. See Android's
[Compose state guide](https://developer.android.com/develop/ui/compose/state)
for the underlying UI-state model.

`InventoryState` is a `sealed interface`: this file defines the possible shapes
of the inventory state. They are `Loading`, `Error`, and `Ready(foods)`.
The screen's `when` expression handles each possibility. `Ready(emptyList())`
means the query succeeded and there are no food items; it shows the invitation
to add food. `Error` means the query failed; it offers a retry.

### 3. Navigation opens the form

`EatMeApp` creates a navigation controller and a `NavHost`, the area that displays
the active destination. The route strings are `"inventory"` and `"add"`.
Pressing Add Food clears the previous form and navigates to `"add"`.
`launchSingleTop` avoids adding another copy when that destination is already
on top of the navigation stack.

A **back stack** remembers previous destinations. Cancel pops the form from it.
The navigation controller is remembered across recompositions. This is separate
from storing food in Room.

### 4. Typing changes form state

The name text field has a `value` and an `onValueChange` callback. Typing calls
`model.setName(...)`, which updates `SavedStateHandle`. Its `getStateFlow`
exposes the current value and subsequent changes to the screen.

A **Flow** is a stream of values over time. A **StateFlow** also holds the latest
value. The screen uses `collectAsStateWithLifecycle()` to observe these values
as Compose state while respecting the Android screen lifecycle.

The native `DatePickerDialog` supplies the chosen year, month and day. Android's
picker uses a zero-based month; `month + 1` converts it to `LocalDate`'s one-based
month. The form stores the selected date as an ISO string, such as `2026-12-13`.
It displays it using a localized formatter.

### 5. Save validates and writes

`InventoryViewModel.save()` guards against another save while one is pending or
already completed. It marks that validation was attempted, trims the name,
parses the date, and returns without inserting if either required value is
missing. This is why a whitespace-only name fails and past expiry dates remain
allowed.

The actual write happens in `viewModelScope.launch { ... }`. A **coroutine** lets
work suspend while waiting, without blocking the UI thread. The **UI thread**
handles drawing and interaction; keeping it free keeps the app responsive.
`viewModelScope` ties the work to the ViewModel's lifetime. Room's suspending
DAO operation handles its asynchronous database execution; `launch` alone does
not automatically move arbitrary blocking work to a background thread.

The DAO insert is declared `suspend`, meaning it can suspend a coroutine until
its result is ready. Database failures become `saveFailed`, and the form stays
open so the user can retry. `CancellationException` is rethrown so lifecycle
cancellation keeps its normal meaning. `finally` clears the saving flag.

After a successful insert, `saveCompleted` becomes true. The form's
`LaunchedEffect` reacts to this change by returning to Inventory and clearing
the form. `LaunchedEffect` is Compose's way to run coroutine work associated
with a composition and a changing key, rather than on every recomposition.

### 6. Room stores and publishes the change

`Food.kt` contains four small pieces:

| Declaration | Responsibility |
| --- | --- |
| `Food` | An entity: one object maps to one row in the `foods` table. |
| `FoodDao` | Data Access Object: declares supported queries and inserts. |
| `FoodDatabase` | Room database definition: declares its entities, schema version and DAO. |
| `ExpiryGroup` | Calculates the display group for an item and a supplied local date. |

Room's generated implementation performs the actual SQL work. You edit these
source declarations, not the generated implementation under `app/build/`.
Each food has a generated numeric ID, its name, and its expiry as an epoch day:
the number of calendar days from 1970-01-01. `LocalDate.toEpochDay()` converts the
selected date; `LocalDate.ofEpochDay()` converts it back.

An expiry is a calendar date, so storing a timestamp would introduce a time and
timezone that the user never selected. The inventory compares the saved day
with the device's current local day.

`observeAll()` returns `Flow<List<Food>>`. Room reruns the observed query when
its table changes. Its SQL orders by expiry day, then case-insensitive name,
then ID. SQLite's built-in `NOCASE` collation covers ASCII case folding; this is
not a complete locale-aware alphabetical sort for every language.

### 7. Inventory updates from the database

The ViewModel maps the DAO's lists into `InventoryState.Ready` and exposes a
shared `StateFlow` using `stateIn`. `SharingStarted.WhileSubscribed(5_000)` keeps
the upstream observation alive for five seconds after the last collector stops.
The `5_000` is a delay before stopping observation, not a five-second polling
interval. The retry counter restarts the observation after a query error.

The screen collects that state and groups the ordered foods using
`ExpiryGroup.forFood`. Empty groups are hidden. Rows use the food's stable ID as
their Compose key, so each row remains identifiable even when names match.
There is no separate mutable inventory list to manually update after saving.

```mermaid
sequenceDiagram
    actor User
    participant Screen as Compose screen
    participant VM as InventoryViewModel
    participant DAO as FoodDao / Room
    participant DB as SQLite on device
    User->>Screen: Enter Milk and expiry, then Save
    Screen->>VM: save()
    VM->>VM: Validate and convert date
    VM->>DAO: insert(food)
    DAO->>DB: Insert row
    DB-->>DAO: Commit succeeds
    DAO-->>VM: Insert completes and observed query emits food list
    VM-->>Screen: Saved state and Ready(foods)
    Screen-->>User: Inventory includes Milk
```

The insert result and inventory emission are asynchronous. The screen need not
receive them in the exact same instant; tests wait for the saved row to appear.

## State, persistence and lifecycle are different things

Android can recreate an Activity, for example after rotation. It can also stop
an app's process to reclaim memory. These events make the choice of storage
important.

| State | Where EatMe keeps it | What to expect |
| --- | --- | --- |
| Saved food | Room / SQLite | Survives app restarts. Clearing app data or uninstalling removes it. |
| Unsaved name and selected date | `SavedStateHandle` | Restores through activity recreation and eligible system saved-state restoration after process death. It is not a durable draft store. |
| Saving, validation and error flags | Compose state in the ViewModel | Survive activity recreation while the ViewModel is retained; are not saved as durable state. |
| Current expiry groups | Calculated from food and today's date | Recomputed; not stored in the database. |

The date is refreshed on screen start and every 30 seconds while the inventory
is in the `STARTED` lifecycle state. This handles returning to the app and
crossing midnight without storing a stale expiry category. It is unrelated to
scheduling a reminder. Read the [ViewModel guide](https://developer.android.com/topic/libraries/architecture/viewmodel)
for the Android lifecycle model.

## Design principles, with their tradeoffs

The names below describe jobs in the app, not rules that every Android project
must follow. This section explains the current choices and the alternatives.
Some choices, such as Kotlin, Compose, Room and offline operation, come from the
agreed project direction. Others, such as sharing one ViewModel and accessing
the DAO directly, are implementation choices made to keep this first version
small. They can change when the app's needs change.

### What is a DAO, and why use one?

**DAO stands for Data Access Object.** It is the part of the program that defines
how to read and write stored data. Think of it as a small, named set of database
operations that the rest of the app can call.

EatMe's DAO is `FoodDao` in `Food.kt`. Here is its actual interface:

```kotlin
@Dao
interface FoodDao {
    @Query("SELECT * FROM foods ORDER BY expiryEpochDay, name COLLATE NOCASE, id")
    fun observeAll(): Flow<List<Food>>

    @Insert
    suspend fun insert(food: Food): Long
}
```

An **interface** declares operations without supplying their implementation.
`observeAll()` promises an observable list of food, and `insert()` promises to
save a food and return its generated ID. Room reads the annotations and
generates the implementation during the build. This is why you cannot find a
handwritten body for either function. The [Room DAO documentation](https://developer.android.com/training/data-storage/room/accessing-data)
explains that generation step.

For EatMe, the benefit is a clear place for normal food queries and ordering.
The ViewModel calls `dao.insert(food)` without constructing an SQL statement or
manually reading database rows. A change to the inventory sort order belongs in
this query, and callers receive the new order automatically. Migration SQL has a
separate job: upgrading an old database's structure.

The DAO is different from the data it handles:

| Name | What it represents | Example question it answers |
| --- | --- | --- |
| `Food` | One food item's values | What name and expiry does this item have? |
| `FoodDao` | Operations on saved food | How do I save or observe food? |
| `FoodDatabase` | Room's database definition and access point | Which tables and schema version exist, and how do I obtain the DAO? |

**Alternative and tradeoff:** we could write SQLite operations by hand, but we
would own the SQL execution, row-to-object mapping and observation plumbing.
The Room DAO approach reduces that work and lets Room check queries at compile
time. In exchange, we depend on Room's annotations and generated code. A DAO
does not decide the screen's validation messages: this app's required-name rule
is currently enforced in `InventoryViewModel.save()`.

**When modifying the app:** add an operation to the DAO when a feature needs a
new query, update or deletion. Keep display labels and navigation outside it.

### Why Room instead of a list or a JSON file?

An in-memory list would be easy to start with, but it disappears when the
process ends. EatMe needs inventory to survive restarting the app, so it needs
persistent storage.

A JSON file could provide persistence too. Room is a better fit for this
project's structured collection of individually identified items: it gives us
queries, ordering, observable results and a defined schema upgrade path over
SQLite. It also matches the project's agreed Android storage choice. The
[Room overview](https://developer.android.com/training/data-storage/room)
describes the library's relationship to SQLite.

**Tradeoff:** a file could involve fewer concepts for a tiny fixed dataset.
Room introduces entities, DAOs, KSP and migrations. That cost buys useful
structure as food management grows. It does not automatically provide cloud
sync, backups or permanent protection against uninstalling the app. Those would
be separate features.

### What is a ViewModel, and why does EatMe have one?

A **ViewModel is a holder of screen state and the actions that change it**.
`InventoryViewModel` owns the unsaved form, saving/error flags, inventory
observation and the `save()` action. A `Food` object describes an item; the
ViewModel describes what the current food-management UI is doing. They have
different responsibilities.

For example, clicking Save asks the ViewModel to trim and validate the input,
start the insert, and expose success or failure. Compose reads those results
and decides what to display. Keeping that action together makes it easier to
follow and test than distributing its steps among text fields and buttons.

Android's ViewModel also has a managed lifetime: the activity-scoped instance
is retained through a configuration change such as rotation. The Activity and
its Compose UI can be recreated while that instance continues to hold the
pending save and screen state. A new ordinary object created each time
`onCreate()` runs would need an explicit retention strategy to do the same job.
See the [ViewModel overview](https://developer.android.com/topic/libraries/architecture/viewmodel).

**Alternatives and tradeoffs:** we could keep form values in Compose with
`rememberSaveable`, or coordinate everything in the Activity. A small form can
work that way. EatMe uses a ViewModel to give its two screens a shared owner for
state and asynchronous work, while leaving the Activity focused on starting
the UI. This introduces another class and Android lifecycle concepts; it is a
choice for this flow, not a requirement for every button or composable.

The actual class extends `AndroidViewModel`, which supplies access to the
Application, and obtains the DAO from `EatMeApplication`. It also uses Compose
state for several flags. That is convenient here, but couples the class to
Android and Compose. It is not a completely independent Kotlin business-logic
class. If isolated unit testing becomes awkward, a plain `ViewModel` receiving
a DAO through its constructor would be an option; its creation code would also
need to supply that dependency.

**When modifying the app:** put screen-level actions such as submitting or
retrying in the ViewModel. Keep layout in composables. If several unrelated
screens start depending on the same class, reconsider its scope and size.

### Why do both screens share one ViewModel?

`MainActivity` obtains the ViewModel before calling `EatMeApp`, then passes the
same instance into the navigation host. Its **scope**, meaning the owner that
determines its lifetime, is the Activity rather than an individual navigation
entry.

That lets the Inventory and Add Food destinations use one coordinator for this
small flow. Returning from a successful save does not require passing an entire
new inventory list through navigation: the existing observation supplies it.

**Tradeoff:** form state and inventory state are coupled in one class, and its
lifetime is broader than the form's. That is why entering a new add flow calls
`resetForm()`. As details, editing and other screens arrive, separate
screen-scoped ViewModels may make their independent state easier to manage.
Changing scope also changes when drafts and pending work are discarded, so test
navigation and rotation when making that change.

### Why do we also need SavedStateHandle and Room?

A retained ViewModel stays in memory through Activity recreation; it does not
survive the app process being killed. `SavedStateHandle` lets Android restore
small form values through its eligible saved-state restoration mechanism.
Room keeps the user's saved inventory durably on the device. These address
different events, as the [state and persistence table](#state-persistence-and-lifecycle-are-different-things)
shows.

**Tradeoff:** saving every keystroke to Room could support durable drafts, but
would introduce draft records and their cleanup rules. The current foundation
uses saved state for an unfinished form and Room only after Save succeeds. It
does not promise to recover an unsaved draft after force-stopping or dismissing
the app. Android's [UI state-saving guide](https://developer.android.com/topic/libraries/architecture/saving-states)
explains those lifecycle distinctions.

### Why Flow and coroutines instead of a refresh button?

These tools solve two different problems. Room's observable `Flow` tells the
ViewModel when the saved inventory changes. A coroutine allows the suspending
insert to finish without blocking interaction with the screen.

**Alternative:** after every successful write, we could explicitly load the
inventory again and replace an in-memory list. That would work, but each new
writer, such as a future edit or consume action, would have to remember to
refresh the same list. The observed database query gives the UI one consistent
source for saved inventory.

**Tradeoff:** streams and coroutine lifetimes take time to learn. The existing
`stateIn`, lifecycle-aware collection and cancellation handling manage that
observation and work. They do not make a write immune to process death, and
launching a coroutine alone does not make arbitrary blocking code safe for the
UI thread. When adding a writer, verify both successful persistence and the
resulting screen update.

### Why no repository layer or dependency-injection framework yet?

A **repository** is a component that offers data to the rest of an app while
hiding how it is obtained. It becomes useful when, for example, it must
coordinate a local database and a remote API, or provide shared data policies
to several screens. It is a different role from the DAO's database operations.

EatMe currently has one Android data source, Room. A repository that merely
forwarded these two DAO functions would add another step to follow without yet
coordinating anything. The ViewModel therefore uses the DAO directly. This is
an implementation simplification, not a claim that repositories are bad.

**Dependency injection** means supplying an object's dependencies from outside
it, for example passing a `FoodDao` into a constructor. A framework can automate
that wiring, but constructor injection does not require a framework. The
current ViewModel instead obtains the DAO itself from the Application.

**Tradeoff and revisit point:** direct access is easy to find but makes swapping
in a fake DAO harder. Introduce an appropriate seam when multiple data sources,
shared policies or testing needs justify it. Adding cloud sync will require
decisions about conflicts, ownership and offline behavior; a repository name by
itself does not solve them.

### Why create the database in the Application?

`EatMeApplication` owns one lazily created Room database object for the app
process. Both screens can use it without repeatedly creating database objects
as the UI recomposes. The Activity can be replaced during rotation without
owning the database's lifetime.

**Tradeoff:** retrieving this shared object directly is simple but hides that
dependency inside the ViewModel constructor. This is the coupling described
above. After a process restart there is a new Application and database object;
Room opens the same on-device file, which is why the saved food is still there.
The database object is not itself what preserves the food in memory.

### Why Compose and Material 3?

Compose is the agreed UI toolkit. Its functions describe the screen for current
state, which fits the observed-inventory approach: new state causes Compose to
update the relevant UI. Material 3 supplies the form controls, cards and theme
rather than making this project implement those components from scratch.

**Alternative and tradeoff:** Android's View system with XML layouts could also
build this app. Compose keeps this implementation in Kotlin and makes the
state-to-screen relationship explicit, but requires understanding recomposition
and effects. Material components still need appropriate labels, layout and
real-device checks; using them does not automatically prove accessibility.

### Why dates, generated IDs and migrations?

An expiry is a selected calendar day, so the app stores an epoch day and derives
its group from today's local date. Storing the group itself would make it stale
as time passes. The display rule is small enough to remain a function with an
explicit `today` argument, which makes boundary testing straightforward.

Generated IDs keep two foods distinct even when their names and dates match.
That supports separate inventory entries and gives Compose stable row keys.
Using the name as the primary key would accidentally make a repeated name a
storage conflict.

Migrations protect the existing data when the stored structure changes. The
tradeoff is extra upgrade work, which the [quantity example](#worked-example-1-add-an-optional-quantity)
walks through. The app deliberately has no destructive migration fallback:
a convenient rebuild should not silently erase someone's kitchen inventory.

### How to use these decisions when extending the app

For any proposed change, ask three questions: **who owns the state, who performs
the action, and what must survive a restart?** Use the existing responsibility
boundaries first, then reconsider a boundary when the new requirement puts
pressure on it. A larger architecture is justified by a concrete problem it
solves, not by how many familiar pattern names it contains.

You may see this general arrangement called **MVVM**: Model (the data and its
behavior), View (the UI), and ViewModel (the screen state and actions connecting
them). EatMe uses that separation in a small form. The label is a useful reading
aid, not a promise that the project implements a particular multi-layer template.

## Build it and understand the output

Install the tools described in the Android README. Android Studio can manage
the SDK and emulator; VS Code can edit the same files and run commands in its
terminal. A connected phone must have USB debugging enabled and authorized.
The [official command-line build guide](https://developer.android.com/build/building-cmdline)
explains Gradle's build and install tasks.

From the repository root:

```sh
make android-build   # compile and package the debug APK
make android-test    # run local JVM tests, including Robolectric UI tests
make android-lint    # static Android checks
```

For Gradle commands, move into the Android project first:

```sh
cd android
./gradlew installDebug                # install on a connected device/emulator
./gradlew connectedDebugAndroidTest   # run device/emulator tests
```

On Windows use `gradlew.bat` in place of `./gradlew`; the root Make targets
require a suitable Make and shell environment. Once installed, open EatMe from
the Android app launcher.

The first build downloads tools and libraries, and usually takes substantially
longer than later incremental builds. Gradle checks task inputs and reuses
unchanged outputs. `UP-TO-DATE` in its log means a task's output was reused.
`BUILD SUCCESSFUL` means the requested tasks completed; it does not mean every
possible device and behavior has been tested.

The debug APK is `android/app/build/outputs/apk/debug/app-debug.apk`.
Generated code and build reports also live under `android/app/build/`. Those
outputs are ignored by Git. The wrapper and exported Room schema history are
checked in so another checkout can rebuild the app and understand its storage.

### What each check proves

| Check | Coverage and limits |
| --- | --- |
| `FoodTest` | Closes and reopens a disk database, checks row order/IDs, and checks expiry boundaries. Reopening version 1 does not prove a version 1 → 2 migration works. |
| `AddFoodLocalTest` | Runs Compose on Robolectric, an Android simulation inside local JVM tests. Exercises required fields, activity recreation, the native picker and saving. |
| `AddFoodTest` in `src/androidTest` | Runs on a real emulator/device. Exercises the add flow and recreation; sets the date through the ViewModel callback rather than operating the native dialog. |
| `lintDebug` | Finds static Android issues. Passing it does not prove the app behaves correctly at runtime. |

The [Android CI workflow](https://github.com/Louis-Jarvis/EatMe/blob/main/.github/workflows/android-ci.yml)
builds, runs local tests and lint, uploads a debug APK, and runs the device tests
on an API 35 emulator. It is triggered by pushes and pull requests changing
Android files, the Makefile or that workflow. The APK is a downloadable build
artifact, not a Google Play release.

## Worked example 1: add an optional quantity

**Exercise goal:** add free text such as `2 bottles`, while keeping old food
items after an app upgrade. Begin from the version 1 foundation described above,
in a new branch. This recipe changes code; simply reading this page changes
nothing in the app. If the current checkout already has newer schema versions,
choose the appropriate next migration instead of reusing version 2.

The change crosses five places: stored entity, schema upgrade, form state,
save logic and display. Implementing only the text field would lose the quantity
as soon as the form disappears.

### A. Extend the stored model

Add one property to `Food` in `Food.kt`:

```kotlin
@Entity(tableName = "foods")
data class Food(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val expiryEpochDay: Long,
    val quantity: String? = null,
)
```

The question mark allows old items to have no quantity. The Kotlin default
keeps existing calls to `Food(...)` valid; it does not upgrade an existing SQLite
table. Change the `@Database` annotation's version from `1` to `2`, keeping
`exportSchema = true`.

### B. Teach Room to upgrade existing installations

A **schema** is the structure of tables and columns. A **migration** is the
change from one schema version to another. Add a file named
`android/app/src/main/java/com/eatme/app/FoodMigrations.kt`:

```kotlin
package com.eatme.app

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE foods ADD COLUMN quantity TEXT")
    }
}
```

This uses the Room 2.x SQLite API used by this project's dependencies. SQL `TEXT`
is nullable here, so existing rows receive null. In `EatMeApplication.kt`, register
the migration on the existing builder:

```kotlin
Room.databaseBuilder(this, FoodDatabase::class.java, "eatme.db")
    .addMigrations(MIGRATION_1_2)
    .build()
```

Build the app to generate `android/app/schemas/com.eatme.app.FoodDatabase/2.json`.
Commit it alongside the code and retain `1.json`. Avoid hand-editing the exported
files. Uninstalling to make an upgrade error disappear would erase the data you
need to verify. A destructive migration fallback would also defeat this
exercise's preservation goal. The [Room migration guide](https://developer.android.com/training/data-storage/room/migrating-db-versions)
explains schema history and upgrade testing; its latest examples may use newer
Room APIs than this foundation.

### C. Keep quantity in form state

Add these members to `InventoryViewModel`, beside the name state and setter:

```kotlin
val quantity = savedState.getStateFlow("quantity", "")
fun setQuantity(value: String) { savedState["quantity"] = value }
```

Add `savedState["quantity"] = ""` inside `resetForm()`. Otherwise a new item's
form could retain the previous item's quantity.

Inside `save()`, replace the existing `dao.insert(...)` call with:

```kotlin
dao.insert(
    Food(
        name = trimmedName,
        expiryEpochDay = date.toEpochDay(),
        quantity = quantity.value.trim().ifEmpty { null },
    )
)
```

`ifEmpty { null }` converts blank optional input to “unspecified”. Quantity is
free text in this exercise, so `2 bottles` is valid and no numeric parser is
needed.

### D. Connect the form and inventory

Add `<string name="quantity">Quantity (optional)</string>` inside the existing
`strings.xml` resources element.

In `AddFoodScreen`, collect the new state alongside `name` and `expiryDate`:

```kotlin
val quantity by model.quantity.collectAsStateWithLifecycle()
```

Inside the form's `Column`, add this field below the name field:

```kotlin
OutlinedTextField(
    value = quantity,
    onValueChange = model::setQuantity,
    modifier = Modifier.fillMaxWidth(),
    enabled = !model.isSaving,
    label = { Text(stringResource(R.string.quantity)) },
    singleLine = true,
)
```

These UI imports already exist in `EatMeApp.kt`. In the food card's `Column`,
below the name, display a specified quantity:

```kotlin
food.quantity?.let { Text(it) }
```

`let` passes the non-null quantity to its lambda as `it`. An unspecified quantity
therefore adds no extra line to the card.

### E. Verify both a new database and an upgrade

Extend the existing persistence test to insert a quantity and assert it is still
present after reopening. Extend the local UI test to enter `2 bottles`, recreate
the activity, save, and check that the quantity appears on the inventory card.
Also check an empty quantity saves successfully and does not carry over into the
next item's form.

To test upgrading without adding another test library, add the following
function inside the existing `FoodTest` class. Its existing imports suffice.
It creates the original table structure from version 1's exported schema,
sets SQLite's schema version to 1, and then opens it through the new Room builder:

```kotlin
@Test
fun quantityUpgradePreservesExistingFood() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val databaseName = "quantity-upgrade-test.db"
    val day = LocalDate.of(2026, 12, 13).toEpochDay()
    context.deleteDatabase(databaseName)
    context.openOrCreateDatabase(databaseName, Context.MODE_PRIVATE, null).use { old ->
        old.execSQL(
            "CREATE TABLE foods (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "name TEXT NOT NULL, expiryEpochDay INTEGER NOT NULL)"
        )
        old.execSQL(
            "INSERT INTO foods (id, name, expiryEpochDay) VALUES (?, ?, ?)",
            arrayOf<Any>(1L, "Milk", day),
        )
        old.version = 1
    }
    val upgraded = Room.databaseBuilder(context, FoodDatabase::class.java, databaseName)
        .addMigrations(MIGRATION_1_2)
        .build()
    try {
        val original = upgraded.foodDao().observeAll().first().single()
        assertEquals(Food(id = 1L, name = "Milk", expiryEpochDay = day), original)
        upgraded.foodDao().insert(
            Food(name = "Rice", expiryEpochDay = day, quantity = "1 bag")
        )
        val rice = upgraded.foodDao().observeAll().first().single { it.name == "Rice" }
        assertEquals("1 bag", rice.quantity)
    } finally {
        upgraded.close()
        context.deleteDatabase(databaseName)
    }
}
```

This is a focused upgrade test for the current one-table schema. As migration
history grows, Room's schema-based migration testing tools are worth adopting;
this manually constructed version 1 fixture would need to remain faithful to
that original schema.

Run the build, local tests, lint and device tests described above. For a manual
upgrade check, first install version 1 and add Milk, then install your version 2
build over it using the same application ID and signing key. Confirm Milk still
exists without a quantity, then add and reopen a new item with a quantity.
Do not clear app data between those installs.

**Done means:** old food survives, new quantity survives a restart, blank quantity
is allowed, and form recreation retains the unsaved quantity. Include the schema
version change, migration, registration, schema export, UI and tests in the same
feature commit.

## Worked example 2: change “soon” from three days to five

This exercise is independent of the quantity exercise. It changes a display
rule and does not change any database column.

Current behavior is based on `expiryEpochDay - today.toEpochDay()`:

| Days until expiry | Current group | Exercise group |
| --- | --- | --- |
| Negative | Expired | Expired |
| 0 | Expiring Today | Expiring Today |
| 1–3 | Expiring Soon | Expiring Soon |
| 4–5 | Fresh | Expiring Soon |
| 6 or more | Fresh | Fresh |

In `ExpiryGroup.forFood` in `Food.kt`, change this one branch:

```kotlin
days <= 5 -> SOON
```

The surrounding branches stay in their existing order: expired, today, soon,
then fresh. No migration or stored category update is needed, because the group
is derived from the saved date.

In `FoodTest.expiryGroupsIncludeAllBoundaries`, replace `expected` with:

```kotlin
val expected = mapOf(
    -1L to ExpiryGroup.EXPIRED,
    0L to ExpiryGroup.TODAY,
    1L to ExpiryGroup.SOON,
    3L to ExpiryGroup.SOON,
    4L to ExpiryGroup.SOON,
    5L to ExpiryGroup.SOON,
    6L to ExpiryGroup.FRESH,
)
```

Run `make android-test`, then build and inspect items dated today, five days
away and six days away on the device. The boundary cases catch mistakes that a
single “some time soon” example would miss.

If you adopt this as an actual product change, update the agreed MVP rule and
explanations of it. The separate backend also has its own grouping logic in
`backend/src/eatme_backend/routes.py`; reconcile that rule and its tests if the
change should apply there too. The current Android screen does not use that API.
This is an example of why a small code edit can still need a wider consistency
check.

## A repeatable way to make your next change

1. Describe the visible result: “show an optional quantity under each food name”.
2. Locate the owner using the file map. Decide whether the change affects UI,
   form state, durable data, business rules, or several of them.
3. Trace one existing example through those places before editing.
4. If stored structure changes, design the version upgrade before modifying the
   database. Keep old data available for the test.
5. Make the smallest complete change and add a check of the user-visible result
   or important boundary.
6. Run the relevant checks. Inspect the app on a device/emulator for layout,
   keyboard, navigation and lifecycle behavior that compilation cannot prove.
7. Read the diff, update affected documentation, then commit a single coherent
   change. Generated build output belongs outside the commit; schema history
   belongs inside it.

Try explaining `save()` out loud without reading it, then check your explanation
against the file. Next, follow the inventory observation in the opposite
direction: start with a displayed card and find the database query feeding it.
Being able to follow both paths is a useful checkpoint before extending the app.
