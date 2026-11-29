# Process death: the saved-state bug QA never catches

A one-screen order draft (quantity, checkout step, delivery note) built
with Jetpack Compose and a `ViewModel`. Two product flavors:

| Flavor | applicationId | ViewModel state |
|---|---|---|
| `broken` | `dev.shipit.processdeathsavedstate.broken` | memory only |
| `fixed` | `dev.shipit.processdeathsavedstate.fixed` | mirrored into `SavedStateHandle` |

The screen also shows the **process ID** and whether the activity was
**restored from saved state** (`savedInstanceState != null`), so you can
see when a new process starts and when the system restores the activity.

## What breaks

The Android docs say "ViewModels are destroyed during a system-initiated
process death", while saved state survives it
([Saving UI states](https://developer.android.com/topic/libraries/architecture/saving-states)).
A ViewModel does survive configuration changes, so rotating the device,
the check QA usually does, passes.

In the `broken` flavor, `OrderViewModel` keeps everything in
`mutableStateOf` fields. After the app is backgrounded and its process is
killed, reopening it shows:

- a new process ID,
- `Restored from saved state: yes`. The system recreated the activity
  from its saved Bundle.
- the summary panel still open, because that flag uses `rememberSaveable`,
- but quantity 1, step 1 and an empty note. The ViewModel started from scratch.

## The fix

`app/src/fixed/.../OrderViewModel.kt` takes a `SavedStateHandle` in its
constructor. The default `viewModel()` factory supplies it
([SavedStateHandle guide](https://developer.android.com/topic/libraries/architecture/viewmodel/viewmodel-savedstate)).
Each field starts from `handle[key]`, and each change is written back
with `handle[key] = value`. The demo uses plain `get`/`set` rather than
the `saveable` delegate, which the Compose state-saving page marks as
experimental.

Keep saved state small. The docs say to store primitives and small
objects such as IDs, and to put large data in local persistence.

## Build

```sh
./gradlew assembleBrokenDebug assembleFixedDebug
```

APKs: `app/build/outputs/apk/{broken,fixed}/debug/`.

## Reproduce on an emulator

```sh
adb install -r app/build/outputs/apk/broken/debug/app-broken-debug.apk
adb shell monkey -p dev.shipit.processdeathsavedstate.broken \
    -c android.intent.category.LAUNCHER 1
```

1. Tap **Add one** twice, **Next step** once and **Show summary**, then type a
   delivery note.
2. Tap **Recreate activity**. The process ID stays the same and the
   values are kept. This is what a rotation check sees.
3. Press HOME, then kill the backgrounded process:

   ```sh
   adb shell am kill dev.shipit.processdeathsavedstate.broken
   ```

4. Reopen the app from the launcher or Recents. Do not swipe it away
   first: removing the task also discards its saved state. The process ID
   is new, the summary panel is open, and the draft is reset.

Repeat with the `fixed` APK and package name `.fixed`. The draft comes back.

Notes:

- `am kill` "kills only processes that are safe to kill and that will not
  impact the user experience"
  ([adb docs](https://developer.android.com/tools/adb)). Background the app
  first. `am force-stop` is a different test: it clears the task and its
  saved state.
- Developer options > **Don't keep activities** destroys each activity
  when you leave it
  ([dev options](https://developer.android.com/studio/debug/dev-options)).
  The process stays alive, but the ViewModel is not kept, so it also
  exposes the broken flavor. CHECK: run this on the capture emulator to
  confirm.
- **Recreate activity** calls `Activity.recreate()` to stand in for a
  rotation. CHECK: the claim that this takes the same ViewModel-retaining
  path as a configuration change is not yet verified against the
  reference docs.

## Layout

- `app/src/main/.../MainActivity.kt` shows the process ID and the restored flag.
- `app/src/main/.../OrderScreen.kt` is the shared Compose UI, with the
  `rememberSaveable` summary toggle.
- `app/src/broken/.../OrderViewModel.kt` keeps the state in memory only.
- `app/src/fixed/.../OrderViewModel.kt` backs the state with `SavedStateHandle`.
