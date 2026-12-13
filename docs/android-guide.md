# Understanding and changing the Android app

This is a guided tour of the Android foundation introduced in commit `b57b6d8`.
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
[Android README](https://github.com/Louis-Jarvis/EatMe/blob/b57b6d8/android/README.md)
has the initial setup instructions.

## A useful reading order

All source links below point to the foundation commit, so they remain a stable
reference if the app changes. In your editor, use the same paths in your current
checkout to see the latest implementation. Paths in this guide start at the
repository root unless a command says otherwise.

| Read | File | Question it answers |
| --- | --- | --- |
| 1 | [MainActivity.kt](https://github.com/Louis-Jarvis/EatMe/blob/b57b6d8/android/app/src/main/java/com/eatme/app/MainActivity.kt) | How does the screen start? |
| 2 | [EatMeApp.kt](https://github.com/Louis-Jarvis/EatMe/blob/b57b6d8/android/app/src/main/java/com/eatme/app/EatMeApp.kt) | What is displayed and how do screens connect? |
| 3 | [InventoryViewModel.kt](https://github.com/Louis-Jarvis/EatMe/blob/b57b6d8/android/app/src/main/java/com/eatme/app/InventoryViewModel.kt) | Who owns the form, validates it and saves food? |
| 4 | [Food.kt](https://github.com/Louis-Jarvis/EatMe/blob/b57b6d8/android/app/src/main/java/com/eatme/app/Food.kt) | What is stored and how is it queried? |
| 5 | [EatMeApplication.kt](https://github.com/Louis-Jarvis/EatMe/blob/b57b6d8/android/app/src/main/java/com/eatme/app/EatMeApplication.kt) | Where is the database created? |
| 6 | [FoodTest.kt](https://github.com/Louis-Jarvis/EatMe/blob/b57b6d8/android/app/src/test/java/com/eatme/app/FoodTest.kt) and [AddFoodLocalTest.kt](https://github.com/Louis-Jarvis/EatMe/blob/b57b6d8/android/app/src/test/java/com/eatme/app/AddFoodLocalTest.kt) | What behavior do the local tests prove? |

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
    DAO-->>VM: Insert completes; observed query emits food list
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

| Principle | Where you can see it | Why it helps / what to revisit |
| --- | --- | --- |
| Offline operation | Room is the inventory store; no Android API client exists. | The core flow works without a server. Sync will need its own design. |
| UI state and user actions have a clear direction | Compose reads state and calls ViewModel methods; Room changes flow back to the UI. | A save has one traceable path. This is often called unidirectional data flow. |
| Responsibilities are separated | Screens render; ViewModel coordinates; DAO defines storage operations. | You can find a change's owner without a large framework. Some files hold several small related declarations. |
| Keep the current structure small | ViewModel obtains the DAO directly from the Application. | There is no repository, use-case layer or dependency-injection framework to learn first. If multiple data sources or extensive test substitution are needed, revisit that boundary. |
| Persistent data drives inventory | The screen observes the Room query. | A failed write does not leave a separate UI list pretending the save succeeded. |
| Validate before saving | `save()` checks required fields; flags expose errors and prevent repeat submissions. | Invalid form input stays out of storage through this path. Any future import or other writer needs its own validation boundary. |
| Derive calendar behavior from dates | Epoch-day storage and `ExpiryGroup.forFood(food, today)`. | Boundaries can be tested without depending on the machine's clock. |
| Keep display text in resources | `android/app/src/main/res/values/strings.xml`. | Labels are easier to find and translate. Current UI tests use English text selectors, so text edits can affect tests. |
| Preserve existing data during upgrades | Versioned schema export; no destructive migration fallback. | A schema change needs an explicit upgrade path and tests. |

This is a small ViewModel-based app, not a complete implementation of every
pattern called “MVVM” or “Clean Architecture”. Follow the concrete responsibilities
above when deciding where a change belongs.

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

The [Android CI workflow](https://github.com/Louis-Jarvis/EatMe/blob/b57b6d8/.github/workflows/android-ci.yml)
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
