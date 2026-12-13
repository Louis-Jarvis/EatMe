# EatMe Android

An offline Kotlin / Jetpack Compose app. Add a food name and expiry date, then
view inventory grouped by expiry. Room stores food on the device; no backend,
account or network connection is needed. The minimum Android version is 8.0
(API 26).

## Run

Open this `android/` directory in Android Studio. Install Android SDK 36, use
JDK 17, let Gradle sync, then run `app` on an emulator or Android device.
Android Studio can use its bundled JDK. For command-line builds, set `JAVA_HOME`
and `ANDROID_HOME`, or set `sdk.dir` in an untracked `local.properties` file.

```sh
cd android
./gradlew assembleDebug testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest # requires a running emulator or device
```

From the repository root, `make android-build`, `make android-test` and
`make android-lint` run the equivalent tasks.

The APK is `app/build/outputs/apk/debug/app-debug.apk`. CI builds and uploads
it, runs local tests and lint, and exercises the add-food flow on an emulator.
The database test closes and reopens a disk database to verify persistence.

## VS Code or a terminal

VS Code can edit the project. Install JDK 17 and Android SDK 36, set
`JAVA_HOME` and `ANDROID_HOME`, and start an Android emulator or connect an
Android phone with USB debugging enabled. Accept the phone's debugging prompt.
Android Studio provides the simplest way to install the SDK and create an
emulator; it is optional as an editor.

```sh
cd android
./gradlew installDebug
```

Open EatMe from the device's app launcher after installation. The Android app
runs on the phone or emulator, and does not need the Python backend running.
See [Android run instructions](https://developer.android.com/studio/run) and
[command-line builds](https://developer.android.com/build/building-cmdline).

## Scope

Included: navigation, required-field validation, a native date picker, saved
form state across recreation, Room persistence, expiry groups, loading/error
states and an empty inventory invitation. Names are trimmed on save. Past
expiry dates are allowed. Each save creates a separate item.

Next: optional food fields, duplicate warnings, details/edit/consume/delete,
and local reminders. Cloud sync and authentication are later work. There is
no destructive database migration fallback; future schema changes need a
migration. Uninstalling or clearing app data removes the local inventory.
