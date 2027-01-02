# The Android Career Accelerator: course code

Code for the course *The Android Career Accelerator*: the labs, and runnable versions of the chapter examples. Every example that a chapter calls broken has a test that shows it breaking.

## Get started

```bash
git clone https://github.com/Mobile-Architecture-Dev/android-accelerator.git
cd android-accelerator
./gradlew build
```

You need JDK 17 or newer and the Android SDK. Android Studio brings both. If the build asks for a missing SDK platform, install it in the SDK Manager. The whole build needs up to 6 GB of memory. If your computer has less, build only the module you're working on. `main` always builds, and it contains the starter code and the finished version of every lab.

Part 19 also builds for the iPhone. The first time, Gradle downloads the Kotlin/Native compiler for that (more than 1 GB). On a Mac, you need Xcode for it. If you don't have Xcode, build only the modules you're working on.

## Do a lab

Each lab has two folders next to each other:

| Folder | Contains |
|---|---|
| `chCC-<lab>-start` | The starter code. Work here |
| `chCC-<lab>-solution` | The finished lab |

```bash
git switch -c my-labs              # keep your work on your own branch
./gradlew :part-03-os-internals:ch04-mini-looper-start:test
git diff --no-index part-03-os-internals/ch04-mini-looper-start/src part-03-os-internals/ch04-mini-looper-solution/src
```

Tests in `src/androidTest` need a device or an emulator. Run them with `:connectedDebugAndroidTest` instead of `:test`.

Some starter tests fail until you finish the lab. `./gradlew build` skips those, so run them by name as shown above.

## What's inside

| Chapter | Folder | What it is |
|---|---|---|
| 0.1 | [`part-00-orientation/ch01-adb-scripts`](part-00-orientation/ch01-adb-scripts) | Script that checks a screen survives process death |
| 0.2 | [`part-00-orientation/ch02-search-presenter`](part-00-orientation/ch02-search-presenter) | The search race condition, broken and fixed |
| 0.3 | [`part-00-orientation/ch03-ecosystem-app`](part-00-orientation/ch03-ecosystem-app) | Small app: Compose BOM, AGP 9 setup, minor-release API check |
| 1.1 | [`part-01-kotlin-jvm/ch01-examples`](part-01-kotlin-jvm/ch01-examples) | Kotlin examples, one package per section |
| 1.1 | [`part-01-kotlin-jvm/ch01-fragment-lazy`](part-01-kotlin-jvm/ch01-fragment-lazy) | The Fragment `lazy` trap from 1.1.6 |
| 1.1 | [`part-01-kotlin-jvm/ch01-util-zoo-start`](part-01-kotlin-jvm/ch01-util-zoo-start) | 🛠️ Lab: starter code |
| 1.1 | [`part-01-kotlin-jvm/ch01-util-zoo-solution`](part-01-kotlin-jvm/ch01-util-zoo-solution) | 🛠️ Lab: finished |
| 1.2 | [`part-01-kotlin-jvm/ch02-examples`](part-01-kotlin-jvm/ch02-examples) | Generics, variance and erasure examples, one package per section |
| 1.2 | [`part-01-kotlin-jvm/ch02-event-bus-start`](part-01-kotlin-jvm/ch02-event-bus-start) | 🛠️ Lab: starter code |
| 1.2 | [`part-01-kotlin-jvm/ch02-event-bus-solution`](part-01-kotlin-jvm/ch02-event-bus-solution) | 🛠️ Lab: finished |
| 1.3 | [`part-01-kotlin-jvm/ch03-examples`](part-01-kotlin-jvm/ch03-examples) | Lambda, inline, delegation and Java-interop examples, with tests that check the generated code |
| 1.3 | [`part-01-kotlin-jvm/ch03-bytecode-start`](part-01-kotlin-jvm/ch03-bytecode-start) | 🛠️ Lab: starter code |
| 1.3 | [`part-01-kotlin-jvm/ch03-bytecode-solution`](part-01-kotlin-jvm/ch03-bytecode-solution) | 🛠️ Lab: finished |
| 1.4 | [`part-01-kotlin-jvm/ch04-examples`](part-01-kotlin-jvm/ch04-examples) | Kotlin 2.x examples: guards, context parameters, backing fields, smart casts |
| 1.4 | [`part-01-kotlin-jvm/ch04-upgrade-start`](part-01-kotlin-jvm/ch04-upgrade-start) | 🛠️ Lab: starter code |
| 1.4 | [`part-01-kotlin-jvm/ch04-upgrade-solution`](part-01-kotlin-jvm/ch04-upgrade-solution) | 🛠️ Lab: finished |
| 1.5 | [`part-01-kotlin-jvm/ch05-examples`](part-01-kotlin-jvm/ch05-examples) | Races, locks, thread pools, singletons and map internals, with tests that show each bug |
| 1.5 | [`part-01-kotlin-jvm/ch05-counter-start`](part-01-kotlin-jvm/ch05-counter-start) | 🛠️ Lab: starter code |
| 1.5 | [`part-01-kotlin-jvm/ch05-counter-solution`](part-01-kotlin-jvm/ch05-counter-solution) | 🛠️ Lab: finished |
| 1.6 | [`part-01-kotlin-jvm/ch06-examples`](part-01-kotlin-jvm/ch06-examples) | Reference types, GC roots and a generational GC demo |
| 1.6 | [`part-01-kotlin-jvm/ch06-activity-leaks`](part-01-kotlin-jvm/ch06-activity-leaks) | Five ways to leak an Activity, and the fixes, tested with Robolectric |
| 1.6 | [`part-01-kotlin-jvm/ch06-leak-watcher-start`](part-01-kotlin-jvm/ch06-leak-watcher-start) | 🛠️ Lab: starter code |
| 1.6 | [`part-01-kotlin-jvm/ch06-leak-watcher-solution`](part-01-kotlin-jvm/ch06-leak-watcher-solution) | 🛠️ Lab: finished |
| 2.1 | [`part-02-coroutines/ch01-examples`](part-02-coroutines/ch01-examples) | Suspending vs blocking, builders, scopes, dispatchers and parallel loading, tested with a virtual clock |
| 2.1 | [`part-02-coroutines/ch01-android-scopes`](part-02-coroutines/ch01-android-scopes) | `Main` vs `Main.immediate`, `viewModelScope` and `lifecycleScope`, tested with Robolectric |
| 2.1 | [`part-02-coroutines/ch01-dashboard-start`](part-02-coroutines/ch01-dashboard-start) | 🛠️ Lab: starter code |
| 2.1 | [`part-02-coroutines/ch01-dashboard-solution`](part-02-coroutines/ch01-dashboard-solution) | 🛠️ Lab: finished |
| 2.2 | [`part-02-coroutines/ch02-examples`](part-02-coroutines/ch02-examples) | Cancellation, exceptions, supervisors and scopes: each trap next to its fix |
| 2.2 | [`part-02-coroutines/ch02-escape-room-start`](part-02-coroutines/ch02-escape-room-start) | 🛠️ Lab: starter code |
| 2.2 | [`part-02-coroutines/ch02-escape-room-solution`](part-02-coroutines/ch02-escape-room-solution) | 🛠️ Lab: finished |
| 2.3 | [`part-02-coroutines/ch03-examples`](part-02-coroutines/ch03-examples) | A state machine by hand, interceptors, the scheduler, callback wrappers and a cost demo |
| 2.3 | [`part-02-coroutines/ch03-main-dispatcher`](part-02-coroutines/ch03-main-dispatcher) | How `Dispatchers.Main` and `delay()` use a Handler, tested with Robolectric |
| 2.3 | [`part-02-coroutines/ch03-mini-coroutine-start`](part-02-coroutines/ch03-mini-coroutine-start) | 🛠️ Lab: starter code |
| 2.3 | [`part-02-coroutines/ch03-mini-coroutine-solution`](part-02-coroutines/ch03-mini-coroutine-solution) | 🛠️ Lab: finished |
| 2.4 | [`part-02-coroutines/ch04-examples`](part-02-coroutines/ch04-examples) | Operators, `flowOn`, combining, typeahead, backpressure, `callbackFlow` and your own `map`, tested with a virtual clock |
| 2.4 | [`part-02-coroutines/ch04-typeahead-start`](part-02-coroutines/ch04-typeahead-start) | 🛠️ Lab: starter code |
| 2.4 | [`part-02-coroutines/ch04-typeahead-solution`](part-02-coroutines/ch04-typeahead-solution) | 🛠️ Lab: finished |
| 2.5 | [`part-02-coroutines/ch05-examples`](part-02-coroutines/ch05-examples) | `StateFlow`, `SharedFlow`, channels, `stateIn` and one-off events: every claim is a test |
| 2.5 | [`part-02-coroutines/ch05-android-collect`](part-02-coroutines/ch05-android-collect) | Collecting with the lifecycle, in Views and Compose, tested with Robolectric |
| 2.5 | [`part-02-coroutines/ch05-checkout-start`](part-02-coroutines/ch05-checkout-start) | 🛠️ Lab: starter code |
| 2.5 | [`part-02-coroutines/ch05-checkout-solution`](part-02-coroutines/ch05-checkout-solution) | 🛠️ Lab: finished |
| 2.6 | [`part-02-coroutines/ch06-examples`](part-02-coroutines/ch06-examples) | `Mutex`, `Semaphore`, one counter in three ways, a token store, an actor and a pipeline |
| 2.6 | [`part-02-coroutines/ch06-single-flight-start`](part-02-coroutines/ch06-single-flight-start) | 🛠️ Lab: starter code |
| 2.6 | [`part-02-coroutines/ch06-single-flight-solution`](part-02-coroutines/ch06-single-flight-solution) | 🛠️ Lab: finished |
| 2.7 | [`part-02-coroutines/ch07-examples`](part-02-coroutines/ch07-examples) | Virtual time, test dispatchers, Turbine, and tests that lie |
| 2.7 | [`part-02-coroutines/ch07-search-tests-start`](part-02-coroutines/ch07-search-tests-start) | 🛠️ Lab: starter code |
| 2.7 | [`part-02-coroutines/ch07-search-tests-solution`](part-02-coroutines/ch07-search-tests-solution) | 🛠️ Lab: finished |
| 2.8 | [`part-02-coroutines/ch08-examples`](part-02-coroutines/ch08-examples) | RxJava 3 next to coroutines: threads, disposables, operators and bridges |
| 2.8 | [`part-02-coroutines/ch08-strangler-start`](part-02-coroutines/ch08-strangler-start) | 🛠️ Lab: starter code |
| 2.8 | [`part-02-coroutines/ch08-strangler-solution`](part-02-coroutines/ch08-strangler-solution) | 🛠️ Lab: finished |
| 3.1 | [`part-03-os-internals/ch01-process-tree-start`](part-03-os-internals/ch01-process-tree-start) | 🛠️ Lab: starter code |
| 3.1 | [`part-03-os-internals/ch01-process-tree-solution`](part-03-os-internals/ch01-process-tree-solution) | 🛠️ Lab: finished |
| 3.2 | [`part-03-os-internals/ch02-examples`](part-03-os-internals/ch02-examples) | App that logs each step of its own launch, with tests for a device |
| 3.2 | [`part-03-os-internals/ch02-cold-start-start`](part-03-os-internals/ch02-cold-start-start) | 🛠️ Lab: starter code (an app with a slow start) |
| 3.2 | [`part-03-os-internals/ch02-cold-start-solution`](part-03-os-internals/ch02-cold-start-solution) | 🛠️ Lab: finished |
| 3.3 | [`part-03-os-internals/ch03-examples`](part-03-os-internals/ch03-examples) | AIDL, Binder threads, limits, death and Parcelables, with tests for a device |
| 3.3 | [`part-03-os-internals/ch03-big-parcel-start`](part-03-os-internals/ch03-big-parcel-start) | 🛠️ Lab: starter code |
| 3.3 | [`part-03-os-internals/ch03-big-parcel-solution`](part-03-os-internals/ch03-big-parcel-solution) | 🛠️ Lab: finished |
| 3.4 | [`part-03-os-internals/ch04-examples`](part-03-os-internals/ch04-examples) | Handler, `HandlerThread` and idle-handler examples |
| 3.4 | [`part-03-os-internals/ch04-mini-looper-start`](part-03-os-internals/ch04-mini-looper-start) | 🛠️ Lab: starter code |
| 3.4 | [`part-03-os-internals/ch04-mini-looper-solution`](part-03-os-internals/ch04-mini-looper-solution) | 🛠️ Lab: finished |
| 3.5 | [`part-03-os-internals/ch05-examples`](part-03-os-internals/ch05-examples) | DEX headers, garbage, reflection and class loaders, with tests for a device |
| 3.5 | [`part-03-os-internals/ch05-first-launch-start`](part-03-os-internals/ch05-first-launch-start) | 🛠️ Lab: starter code |
| 3.5 | [`part-03-os-internals/ch05-first-launch-solution`](part-03-os-internals/ch05-first-launch-solution) | 🛠️ Lab: finished |
| 3.6 | [`part-03-os-internals/ch06-examples`](part-03-os-internals/ch06-examples) | Process states, trim events and causes of death, with tests for a device |
| 3.6 | [`part-03-os-internals/ch06-coroner-start`](part-03-os-internals/ch06-coroner-start) | 🛠️ Lab: starter code |
| 3.6 | [`part-03-os-internals/ch06-coroner-solution`](part-03-os-internals/ch06-coroner-solution) | 🛠️ Lab: finished |
| 3.7 | [`part-03-os-internals/ch07-examples`](part-03-os-internals/ch07-examples) | The same app with a native library for 4 KB and for 16 KB pages, its own installation data, and a script that offers seven APKs to the installer |
| 3.7 | [`part-03-os-internals/ch07-apk-xray-start`](part-03-os-internals/ch07-apk-xray-start) | 🛠️ Lab: starter code |
| 3.7 | [`part-03-os-internals/ch07-apk-xray-solution`](part-03-os-internals/ch07-apk-xray-solution) | 🛠️ Lab: finished |
| 3.8 | [`part-03-os-internals/ch08-examples`](part-03-os-internals/ch08-examples) | UID, SELinux, permission checks through Binder and scoped storage, with tests for a device |
| 3.8 | [`part-03-os-internals/ch08-doorman-start`](part-03-os-internals/ch08-doorman-start) | 🛠️ Lab: starter code |
| 3.8 | [`part-03-os-internals/ch08-doorman-solution`](part-03-os-internals/ch08-doorman-solution) | 🛠️ Lab: finished |
| 4.1 | [`part-04-components/ch01-examples`](part-04-components/ch01-examples) | Activities that log each callback: another screen, dialogs, rotation, picture-in-picture, with tests for a device |
| 4.1 | [`part-04-components/ch01-mini-lifecycle-start`](part-04-components/ch01-mini-lifecycle-start) | 🛠️ Lab: starter code |
| 4.1 | [`part-04-components/ch01-mini-lifecycle-solution`](part-04-components/ch01-mini-lifecycle-solution) | 🛠️ Lab: finished |
| 4.2 | [`part-04-components/ch02-examples`](part-04-components/ch02-examples) | The survival matrix: marks in six places, and `kill.sh`, which shows what is left after each change |
| 4.2 | [`part-04-components/ch02-three-steps-start`](part-04-components/ch02-three-steps-start) | 🛠️ Lab: starter code |
| 4.2 | [`part-04-components/ch02-three-steps-solution`](part-04-components/ch02-three-steps-solution) | 🛠️ Lab: finished |
| 4.3 | [`part-04-components/ch03-examples`](part-04-components/ch03-examples) | Launch modes, intent flags, `PendingIntent` and package visibility, with tests for a device |
| 4.3 | [`part-04-components/ch03-duplicate-start`](part-04-components/ch03-duplicate-start) | 🛠️ Lab: starter code |
| 4.3 | [`part-04-components/ch03-duplicate-solution`](part-04-components/ch03-duplicate-solution) | 🛠️ Lab: finished |
| 4.4 | [`part-04-components/ch04-examples`](part-04-components/ch04-examples) | Two lifecycles, duplicate observers, the binding leak, commits after the saved state, with tests |
| 4.4 | [`part-04-components/ch04-notes-start`](part-04-components/ch04-notes-start) | 🛠️ Lab: starter code |
| 4.4 | [`part-04-components/ch04-notes-solution`](part-04-components/ch04-notes-solution) | 🛠️ Lab: finished |
| 4.5 | [`part-04-components/ch05-examples`](part-04-components/ch05-examples) | Started, bound and foreground services, receivers, providers and App Startup, with tests for a device, and `probe.sh`, which measures restarts, limits and timeouts |
| 4.5 | [`part-04-components/ch05-night-shift-start`](part-04-components/ch05-night-shift-start) | 🛠️ Lab: starter code |
| 4.5 | [`part-04-components/ch05-night-shift-solution`](part-04-components/ch05-night-shift-solution) | 🛠️ Lab: finished |
| 4.6 | [`part-04-components/ch06-examples`](part-04-components/ch06-examples) | Which context can do what: themes, dialogs, languages, windows, with tests for a device |
| 4.6 | [`part-04-components/ch06-who-am-i-start`](part-04-components/ch06-who-am-i-start) | 🛠️ Lab: starter code |
| 4.6 | [`part-04-components/ch06-who-am-i-solution`](part-04-components/ch06-who-am-i-solution) | 🛠️ Lab: finished |
| 4.7 | [`part-04-components/ch07-nosy-sdk`](part-04-components/ch07-nosy-sdk) | A library with a greedy manifest. The examples and the lab use it |
| 4.7 | [`part-04-components/ch07-examples`](part-04-components/ch07-examples) | Merge rules, two refusals, the local network, exact alarms and the photo picker, with tests for a device |
| 4.7 | [`part-04-components/ch07-door-policy-start`](part-04-components/ch07-door-policy-start) | 🛠️ Lab: starter code |
| 4.7 | [`part-04-components/ch07-door-policy-solution`](part-04-components/ch07-door-policy-solution) | 🛠️ Lab: finished |
| 5.1 | [`part-05-views/ch01-examples`](part-05-views/ch01-examples) | Measure specs, counted layouts and draws, nested weights, a custom view and a custom `ViewGroup`, with tests for a device |
| 5.1 | [`part-05-views/ch01-tags-start`](part-05-views/ch01-tags-start) | 🛠️ Lab: starter code |
| 5.1 | [`part-05-views/ch01-tags-solution`](part-05-views/ch01-tags-solution) | 🛠️ Lab: finished |
| 5.2 | [`part-05-views/ch02-examples`](part-05-views/ch02-examples) | The way of a touch event, logged: intercept, cancel, gesture detectors and nested scrolling, with tests for a device |
| 5.2 | [`part-05-views/ch02-carousel-start`](part-05-views/ch02-carousel-start) | 🛠️ Lab: starter code |
| 5.2 | [`part-05-views/ch02-carousel-solution`](part-05-views/ch02-carousel-solution) | 🛠️ Lab: finished |
| 5.3 | [`part-05-views/ch03-examples`](part-05-views/ch03-examples) | The order inside a frame, the sync barrier, and three kinds of slow frames, with tests for a device |
| 5.3 | [`part-05-views/ch03-detective-start`](part-05-views/ch03-detective-start) | 🛠️ Lab: starter code |
| 5.3 | [`part-05-views/ch03-detective-solution`](part-05-views/ch03-detective-solution) | 🛠️ Lab: finished |
| 5.4 | [`part-05-views/ch04-examples`](part-05-views/ch04-examples) | Counted creates and binds: cache, pool, `DiffUtil`, payloads and prefetching, with tests for a device |
| 5.4 | [`part-05-views/ch04-card-stack-start`](part-05-views/ch04-card-stack-start) | 🛠️ Lab: starter code |
| 5.4 | [`part-05-views/ch04-card-stack-solution`](part-05-views/ch04-card-stack-solution) | 🛠️ Lab: finished |
| 5.5 | [`part-05-views/ch05-examples`](part-05-views/ch05-examples) | Animators, transitions, a flying photo, `MotionLayout`, and a chart with `Path` and `Matrix`, with tests for a device |
| 5.5 | [`part-05-views/ch05-reveal-start`](part-05-views/ch05-reveal-start) | 🛠️ Lab: starter code |
| 5.5 | [`part-05-views/ch05-reveal-solution`](part-05-views/ch05-reveal-solution) | 🛠️ Lab: finished |
| 5.6 | [`part-05-views/ch06-examples`](part-05-views/ch06-examples) | Windows, insets, the keyboard step by step, and an opt-out without effect, with tests for a device |
| 5.6 | [`part-05-views/ch06-chat-start`](part-05-views/ch06-chat-start) | 🛠️ Lab: starter code |
| 5.6 | [`part-05-views/ch06-chat-solution`](part-05-views/ch06-chat-solution) | 🛠️ Lab: finished |
| 6.1 | [`part-06-compose/ch01-examples`](part-06-compose/ch01-examples) | An inbox, boxes with counted pixels, previews for ten situations, with tests |
| 6.1 | [`part-06-compose/ch01-profile-start`](part-06-compose/ch01-profile-start) | 🛠️ Lab: starter code |
| 6.1 | [`part-06-compose/ch01-profile-solution`](part-06-compose/ch01-profile-solution) | 🛠️ Lab: finished |
| 6.2 | [`part-06-compose/ch02-examples`](part-06-compose/ch02-examples) | Four counters that remember differently, state holders, derived state and counted recompositions, with tests |
| 6.2 | [`part-06-compose/ch02-pizza-start`](part-06-compose/ch02-pizza-start) | 🛠️ Lab: starter code |
| 6.2 | [`part-06-compose/ch02-pizza-solution`](part-06-compose/ch02-pizza-solution) | 🛠️ Lab: finished |
| 6.3 | [`part-06-compose/ch03-examples`](part-06-compose/ch03-examples) | Stale and fresh timers, the order of all effects, a message with a receipt, with tests |
| 6.3 | [`part-06-compose/ch03-quiz-start`](part-06-compose/ch03-quiz-start) | 🛠️ Lab: starter code |
| 6.3 | [`part-06-compose/ch03-quiz-solution`](part-06-compose/ch03-quiz-solution) | 🛠️ Lab: finished |
| 6.4 | [`part-06-compose/ch04-examples`](part-06-compose/ch04-examples) | Keys, sticky headers, a grid, and Paging with a retry, with tests |
| 6.4 | [`part-06-compose/ch04-feed-start`](part-06-compose/ch04-feed-start) | 🛠️ Lab: starter code |
| 6.4 | [`part-06-compose/ch04-feed-solution`](part-06-compose/ch04-feed-solution) | 🛠️ Lab: finished |
| 6.5 | [`part-06-compose/ch05-examples`](part-06-compose/ch05-examples) | Resources in two languages, a theme with own tokens, a chip with slots, with tests |
| 6.5 | [`part-06-compose/ch05-tokens-start`](part-06-compose/ch05-tokens-start) | 🛠️ Lab: starter code |
| 6.5 | [`part-06-compose/ch05-tokens-solution`](part-06-compose/ch05-tokens-solution) | 🛠️ Lab: finished |
| 6.6 | [`part-06-compose/ch06-examples`](part-06-compose/ch06-examples) | A custom layout, drawing, animations, a swipe-to-reveal card, nested scrolling, and a `Modifier.Node`, with tests |
| 6.6 | [`part-06-compose/ch06-deck-start`](part-06-compose/ch06-deck-start) | 🛠️ Lab: starter code |
| 6.6 | [`part-06-compose/ch06-deck-solution`](part-06-compose/ch06-deck-solution) | 🛠️ Lab: finished |
| 6.7 | [`part-06-compose/ch07-examples`](part-06-compose/ch07-examples) | What the compiler makes of a composable, the three phases, a gap buffer, and a composition without any UI, with tests |
| 6.7 | [`part-06-compose/ch07-xray-start`](part-06-compose/ch07-xray-start) | 🛠️ Lab: starter code |
| 6.7 | [`part-06-compose/ch07-xray-solution`](part-06-compose/ch07-xray-solution) | 🛠️ Lab: finished |
| 6.8 | [`part-06-compose/ch08-examples`](part-06-compose/ch08-examples) | Snapshots, conflicts, three phases while scrolling, and state from two threads, with tests |
| 6.8 | [`part-06-compose/ch08-radar-start`](part-06-compose/ch08-radar-start) | 🛠️ Lab: starter code |
| 6.8 | [`part-06-compose/ch08-radar-solution`](part-06-compose/ch08-radar-solution) | 🛠️ Lab: finished |
| 6.9 | [`part-06-compose/ch09-examples`](part-06-compose/ch09-examples) | What is skipped and what is not, compiler reports, and a stability configuration, with tests |
| 6.9 | [`part-06-compose/ch09-ticker-start`](part-06-compose/ch09-ticker-start) | 🛠️ Lab: starter code |
| 6.9 | [`part-06-compose/ch09-ticker-solution`](part-06-compose/ch09-ticker-solution) | 🛠️ Lab: finished |
| 6.10 | [`part-06-compose/ch10-examples`](part-06-compose/ch10-examples) | Compose in views, views in Compose, reused views, and four times of disposal, with tests |
| 6.10 | [`part-06-compose/ch10-bridge-start`](part-06-compose/ch10-bridge-start) | 🛠️ Lab: starter code |
| 6.10 | [`part-06-compose/ch10-bridge-solution`](part-06-compose/ch10-bridge-solution) | 🛠️ Lab: finished |
| 6.11 | [`part-06-compose/ch11-examples`](part-06-compose/ch11-examples) | Tests for state, screens, semantics and the clock |
| 6.11 | [`part-06-compose/ch11-cart-start`](part-06-compose/ch11-cart-start) | 🛠️ Lab: starter code |
| 6.11 | [`part-06-compose/ch11-cart-solution`](part-06-compose/ch11-cart-solution) | 🛠️ Lab: finished |
| 7.1 | [`part-07-navigation/ch01-examples`](part-07-navigation/ch01-examples) | Type-safe Navigation 2, Navigation 3, results, ViewModel scopes and modular entries, with tests |
| 7.1 | [`part-07-navigation/ch01-tabs-start`](part-07-navigation/ch01-tabs-start) | 🛠️ Lab: starter code |
| 7.1 | [`part-07-navigation/ch01-tabs-solution`](part-07-navigation/ch01-tabs-solution) | 🛠️ Lab: finished |
| 7.2 | [`part-07-navigation/ch02-examples`](part-07-navigation/ch02-examples) | Who gets "back", a predictive back animation, and an old activity with its opt-out, with tests |
| 7.2 | [`part-07-navigation/ch02-peek-start`](part-07-navigation/ch02-peek-start) | 🛠️ Lab: starter code |
| 7.2 | [`part-07-navigation/ch02-peek-solution`](part-07-navigation/ch02-peek-solution) | 🛠️ Lab: finished |
| 7.3 | [`part-07-navigation/ch03-examples`](part-07-navigation/ch03-examples) | App Links, Navigation 3 deep links, the install referrer and a doorman for intents, with tests |
| 7.3 | [`part-07-navigation/ch03-link-start`](part-07-navigation/ch03-link-start) | 🛠️ Lab: starter code |
| 7.3 | [`part-07-navigation/ch03-link-solution`](part-07-navigation/ch03-link-solution) | 🛠️ Lab: finished |
| 7.4 | [`part-07-navigation/ch04-examples`](part-07-navigation/ch04-examples) | Panes, bar or rail, hinges, keys, and an activity with a locked orientation, with tests |
| 7.4 | [`part-07-navigation/ch04-mail-start`](part-07-navigation/ch04-mail-start) | 🛠️ Lab: starter code |
| 7.4 | [`part-07-navigation/ch04-mail-solution`](part-07-navigation/ch04-mail-solution) | 🛠️ Lab: finished |
| 8.1 | [`part-08-inclusive/ch01-examples`](part-08-inclusive/ch01-examples) | Merged and rewritten semantics, custom actions, reading order, a painted view with a delegate, and the scanner, with tests (also on a device) |
| 8.1 | [`part-08-inclusive/ch01-shop-start`](part-08-inclusive/ch01-shop-start) | 🛠️ Lab: starter code |
| 8.1 | [`part-08-inclusive/ch01-shop-solution`](part-08-inclusive/ch01-shop-solution) | 🛠️ Lab: finished |
| 8.2 | [`part-08-inclusive/ch02-examples`](part-08-inclusive/ch02-examples) | Plurals in three languages, ICU messages, prices, dates, right-to-left and the app language, with tests |
| 8.2 | [`part-08-inclusive/ch02-receipt-start`](part-08-inclusive/ch02-receipt-start) | 🛠️ Lab: starter code |
| 8.2 | [`part-08-inclusive/ch02-receipt-solution`](part-08-inclusive/ch02-receipt-solution) | 🛠️ Lab: finished |
| 8.3 | [`part-08-inclusive/ch03-examples`](part-08-inclusive/ch03-examples) | What a phone and its network can do, and what follows from that, with tests |
| 8.3 | [`part-08-inclusive/ch03-feed-start`](part-08-inclusive/ch03-feed-start) | 🛠️ Lab: starter code |
| 8.3 | [`part-08-inclusive/ch03-feed-solution`](part-08-inclusive/ch03-feed-solution) | 🛠️ Lab: finished |
| 9.1 | [`part-09-architecture/ch01-examples`](part-09-architecture/ch01-examples) | One source of truth against two, the direction of dependencies, and a use case that does nothing |
| 9.1 | [`part-09-architecture/ch01-diet-start`](part-09-architecture/ch01-diet-start) | 🛠️ Lab: starter code |
| 9.1 | [`part-09-architecture/ch01-diet-solution`](part-09-architecture/ch01-diet-solution) | 🛠️ Lab: finished |
| 9.2 | [`part-09-architecture/ch02-examples`](part-09-architecture/ch02-examples) | Where a ViewModel is during a rotation, what reaches the Bundle, sticky LiveData, and owners in Compose |
| 9.2 | [`part-09-architecture/ch02-keeper-start`](part-09-architecture/ch02-keeper-start) | 🛠️ Lab: starter code |
| 9.2 | [`part-09-architecture/ch02-keeper-solution`](part-09-architecture/ch02-keeper-solution) | 🛠️ Lab: finished |
| 9.3 | [`part-09-architecture/ch03-examples`](part-09-architecture/ch03-examples) | The same screen as MVP, MVVM, MVI, and with Molecule |
| 9.3 | [`part-09-architecture/ch03-vending-start`](part-09-architecture/ch03-vending-start) | 🛠️ Lab: starter code |
| 9.3 | [`part-09-architecture/ch03-vending-solution`](part-09-architecture/ch03-vending-solution) | 🛠️ Lab: finished |
| 9.4 | [`part-09-architecture/ch04-examples`](part-09-architecture/ch04-examples) | Mappers, errors as values, and what runCatching does to a cancellation |
| 9.4 | [`part-09-architecture/ch04-god-start`](part-09-architecture/ch04-god-start) | 🛠️ Lab: starter code |
| 9.4 | [`part-09-architecture/ch04-god-solution`](part-09-architecture/ch04-god-solution) | 🛠️ Lab: finished |
| 9.5 | [`part-09-architecture/ch05-examples`](part-09-architecture/ch05-examples) | Patterns in small, and the real ones in OkHttp and Retrofit |
| 9.5 | [`part-09-architecture/ch05-courier-start`](part-09-architecture/ch05-courier-start) | 🛠️ Lab: starter code |
| 9.5 | [`part-09-architecture/ch05-courier-solution`](part-09-architecture/ch05-courier-solution) | 🛠️ Lab: finished |
| 9.6 | [`part-09-architecture/ch06-dagger`](part-09-architecture/ch06-dagger) | DI by hand and with Dagger: scopes, qualifiers, multibindings, assisted injection |
| 9.6 | [`part-09-architecture/ch06-hilt`](part-09-architecture/ch06-hilt) | Hilt: scopes, entry points, and replaced modules in tests |
| 9.6 | [`part-09-architecture/ch06-koin`](part-09-architecture/ch06-koin) | Koin, and when it notices that something is missing |
| 9.6 | [`part-09-architecture/ch06-metro`](part-09-architecture/ch06-metro) | A Metro graph |
| 9.6 | [`part-09-architecture/ch06-diy-start`](part-09-architecture/ch06-diy-start) | 🛠️ Lab: starter code |
| 9.6 | [`part-09-architecture/ch06-diy-solution`](part-09-architecture/ch06-diy-solution) | 🛠️ Lab: finished |
| 9.7 | [`part-09-architecture/ch07-shop-app`](part-09-architecture/ch07-shop-app) | Four modules with an api/impl split, and tests that guard the borders |
| 9.7 | [`part-09-architecture/ch07-graph-start`](part-09-architecture/ch07-graph-start) | 🛠️ Lab: starter code |
| 9.7 | [`part-09-architecture/ch07-graph-solution`](part-09-architecture/ch07-graph-solution) | 🛠️ Lab: finished |
| 9.8 | [`part-09-architecture/ch08-examples`](part-09-architecture/ch08-examples) | Server-driven blocks, mini apps, and a ratchet for old code |
| 9.8 | [`part-09-architecture/ch08-sdui-start`](part-09-architecture/ch08-sdui-start) | 🛠️ Lab: starter code |
| 9.8 | [`part-09-architecture/ch08-sdui-solution`](part-09-architecture/ch08-sdui-solution) | 🛠️ Lab: finished |
| 10.1 | [`part-10-data/ch01-examples`](part-10-data/ch01-examples) | HTTP caching, HTTP/1.1 vs HTTP/2, paging, JSON vs protobuf, all against a real local server |
| 10.1 | [`part-10-data/ch01-frugal-start`](part-10-data/ch01-frugal-start) | 🛠️ Lab: starter code |
| 10.1 | [`part-10-data/ch01-frugal-solution`](part-10-data/ch01-frugal-solution) | 🛠️ Lab: finished |
| 10.2 | [`part-10-data/ch02-examples`](part-10-data/ch02-examples) | What OkHttp, Retrofit and Ktor really do: queues, connections, redirects, retries |
| 10.2 | [`part-10-data/ch02-switchboard-start`](part-10-data/ch02-switchboard-start) | 🛠️ Lab: starter code |
| 10.2 | [`part-10-data/ch02-switchboard-solution`](part-10-data/ch02-switchboard-solution) | 🛠️ Lab: finished |
| 10.3 | [`part-10-data/ch03-examples`](part-10-data/ch03-examples) | Gson, Moshi, kotlinx.serialization and protobuf with the same nasty input |
| 10.3 | [`part-10-data/ch03-capsule-start`](part-10-data/ch03-capsule-start) | 🛠️ Lab: starter code |
| 10.3 | [`part-10-data/ch03-capsule-solution`](part-10-data/ch03-capsule-solution) | 🛠️ Lab: finished |
| 10.4 | [`part-10-data/ch04-examples`](part-10-data/ch04-examples) | PKCE, reading a JWT, expiry, forced logout, and a refresh that waits for itself |
| 10.4 | [`part-10-data/ch04-signin`](part-10-data/ch04-signin) | Credential Manager and BiometricPrompt |
| 10.4 | [`part-10-data/ch04-refresh-start`](part-10-data/ch04-refresh-start) | 🛠️ Lab: starter code |
| 10.4 | [`part-10-data/ch04-refresh-solution`](part-10-data/ch04-refresh-solution) | 🛠️ Lab: finished |
| 10.5 | [`part-10-data/ch05-examples`](part-10-data/ch05-examples) | WebSocket and SSE as a Flow, backoff with jitter, gaps and doubles |
| 10.5 | [`part-10-data/ch05-stubborn-start`](part-10-data/ch05-stubborn-start) | 🛠️ Lab: starter code |
| 10.5 | [`part-10-data/ch05-stubborn-solution`](part-10-data/ch05-stubborn-solution) | 🛠️ Lab: finished |
| 10.6 | [`part-10-data/ch06-room`](part-10-data/ch06-room) | Room 3: relations, indexes, query plans, full-text search, invalidation. And DataStore |
| 10.6 | [`part-10-data/ch06-prefs`](part-10-data/ch06-prefs) | How long `apply()` stops the main thread |
| 10.6 | [`part-10-data/ch06-moving-start`](part-10-data/ch06-moving-start) | 🛠️ Lab: starter code |
| 10.6 | [`part-10-data/ch06-moving-solution`](part-10-data/ch06-moving-solution) | 🛠️ Lab: finished |
| 10.7 | [`part-10-data/ch07-examples`](part-10-data/ch07-examples) | Stale-while-revalidate, single flight, layers |
| 10.7 | [`part-10-data/ch07-lru-start`](part-10-data/ch07-lru-start) | 🛠️ Lab: starter code |
| 10.7 | [`part-10-data/ch07-lru-solution`](part-10-data/ch07-lru-solution) | 🛠️ Lab: finished |
| 10.8 | [`part-10-data/ch08-examples`](part-10-data/ch08-examples) | RemoteMediator with Room, cursors, merging, vector clocks, a CRDT |
| 10.8 | [`part-10-data/ch08-worker`](part-10-data/ch08-worker) | The sync engine in WorkManager |
| 10.8 | [`part-10-data/ch08-tunnel-start`](part-10-data/ch08-tunnel-start) | 🛠️ Lab: starter code |
| 10.8 | [`part-10-data/ch08-tunnel-solution`](part-10-data/ch08-tunnel-solution) | 🛠️ Lab: finished |
| 10.9 | [`part-10-data/ch09-pictures`](part-10-data/ch09-pictures) | What a photo costs in memory, and Coil |
| 10.9 | [`part-10-data/ch09-loader-start`](part-10-data/ch09-loader-start) | 🛠️ Lab: starter code |
| 10.9 | [`part-10-data/ch09-loader-solution`](part-10-data/ch09-loader-solution) | 🛠️ Lab: finished |
| 10.10 | [`part-10-data/ch10-examples`](part-10-data/ch10-examples) | Money without Double, splitting, formatting, time zones |
| 10.10 | [`part-10-data/ch10-till-start`](part-10-data/ch10-till-start) | 🛠️ Lab: starter code |
| 10.10 | [`part-10-data/ch10-till-solution`](part-10-data/ch10-till-solution) | 🛠️ Lab: finished |
| 11.1 | [`part-11-background/ch01-examples`](part-11-background/ch01-examples) | Which tool for which job, why a job is waiting, reminders, a wake lock with a limit |
| 11.1 | [`part-11-background/ch01-quota-start`](part-11-background/ch01-quota-start) | 🛠️ Lab: starter code |
| 11.1 | [`part-11-background/ch01-quota-solution`](part-11-background/ch01-quota-solution) | 🛠️ Lab: finished |
| 11.2 | [`part-11-background/ch02-examples`](part-11-background/ch02-examples) | WorkManager: unique work, chains, progress, stop reasons, a worker factory |
| 11.2 | [`part-11-background/ch02-hilt`](part-11-background/ch02-hilt) | A worker that Hilt builds |
| 11.2 | [`part-11-background/ch02-postcards-start`](part-11-background/ch02-postcards-start) | 🛠️ Lab: starter code |
| 11.2 | [`part-11-background/ch02-postcards-solution`](part-11-background/ch02-postcards-solution) | 🛠️ Lab: finished |
| 11.3 | [`part-11-background/ch03-examples`](part-11-background/ch03-examples) | A foreground service with a type, a user-initiated transfer job, a long-running worker |
| 11.3 | [`part-11-background/ch03-lighthouse-start`](part-11-background/ch03-lighthouse-start) | 🛠️ Lab: starter code |
| 11.3 | [`part-11-background/ch03-lighthouse-solution`](part-11-background/ch03-lighthouse-solution) | 🛠️ Lab: finished |
| 11.4 | [`part-11-background/ch04-examples`](part-11-background/ch04-examples) | Channels, chat with direct reply, a Live Update, a push service |
| 11.4 | [`part-11-background/ch04-doorman-start`](part-11-background/ch04-doorman-start) | 🛠️ Lab: starter code |
| 11.4 | [`part-11-background/ch04-doorman-solution`](part-11-background/ch04-doorman-solution) | 🛠️ Lab: finished |
| 11.5 | [`part-11-background/ch05-examples`](part-11-background/ch05-examples) | Shortcuts, a tile, a share target, a Glance widget, AppFunctions |
| 11.5 | [`part-11-background/ch05-treasurer-start`](part-11-background/ch05-treasurer-start) | 🛠️ Lab: starter code |
| 11.5 | [`part-11-background/ch05-treasurer-solution`](part-11-background/ch05-treasurer-solution) | 🛠️ Lab: finished |
| 11.1–11.5 | [`part-11-background/playground`](part-11-background/playground) | An app to try all of Part 11 on a phone: crash, force stop, restart, Doze |
| 12.1 | [`part-12-device/ch01-examples`](part-12-device/ch01-examples) | Location as a Flow, three requests, geofences, a moving marker, small batches, the location button |
| 12.1 | [`part-12-device/ch01-courier-start`](part-12-device/ch01-courier-start) | 🛠️ Lab: starter code |
| 12.1 | [`part-12-device/ch01-courier-solution`](part-12-device/ch01-courier-solution) | 🛠️ Lab: finished |
| 12.2 | [`part-12-device/ch02-examples`](part-12-device/ch02-examples) | The state of the network as a Flow, finding a printer with the system picker |
| 12.2 | [`part-12-device/ch02-frog-start`](part-12-device/ch02-frog-start) | 🛠️ Lab: starter code |
| 12.2 | [`part-12-device/ch02-frog-solution`](part-12-device/ch02-frog-solution) | 🛠️ Lab: finished |
| 12.3 | [`part-12-device/ch03-examples`](part-12-device/ch03-examples) | Background playback, caches, downloads, preloading for a feed, how a player chooses the quality |
| 12.3 | [`part-12-device/ch03-cinema-start`](part-12-device/ch03-cinema-start) | 🛠️ Lab: starter code |
| 12.3 | [`part-12-device/ch03-cinema-solution`](part-12-device/ch03-cinema-solution) | 🛠️ Lab: finished |
| 12.4 | [`part-12-device/ch04-examples`](part-12-device/ch04-examples) | CameraX with Compose: preview, photo, video, reading QR codes |
| 12.4 | [`part-12-device/ch04-gate-start`](part-12-device/ch04-gate-start) | 🛠️ Lab: starter code |
| 12.4 | [`part-12-device/ch04-gate-solution`](part-12-device/ch04-gate-solution) | 🛠️ Lab: finished |
| 12.5 | [`part-12-device/ch05-examples`](part-12-device/ch05-examples) | A heart rate belt, a card over NFC, motion, steps from Health Connect, Google Pay check |
| 12.5 | [`part-12-device/ch05-nurse-start`](part-12-device/ch05-nurse-start) | 🛠️ Lab: starter code |
| 12.5 | [`part-12-device/ch05-nurse-solution`](part-12-device/ch05-nurse-solution) | 🛠️ Lab: finished |
| 12.1–12.5 | [`part-12-device/playground`](part-12-device/playground) | An app to try Part 12 on a phone: location, network, film, camera, sensors |
| 13.1 | [`part-13-testing/ch01-examples`](part-13-testing/ch01-examples) | One shop, tested with fakes and with mocks, and what a refactoring and a bug do to both. A clock from outside |
| 13.1 | [`part-13-testing/ch01-stunt-start`](part-13-testing/ch01-stunt-start) | 🛠️ Lab: starter code |
| 13.1 | [`part-13-testing/ch01-stunt-solution`](part-13-testing/ch01-stunt-solution) | 🛠️ Lab: finished |
| 13.2 | [`part-13-testing/ch02-examples`](part-13-testing/ch02-examples) | JUnit 6 with parameters, Truth, AssertK, MockK and Mockito, four traps with mocks, a ViewModel, a web server, a database in memory |
| 13.2 | [`part-13-testing/ch02-inspector-start`](part-13-testing/ch02-inspector-start) | 🛠️ Lab: starter code |
| 13.2 | [`part-13-testing/ch02-inspector-solution`](part-13-testing/ch02-inspector-solution) | 🛠️ Lab: finished |
| 13.3 | [`part-13-testing/ch03-examples`](part-13-testing/ch03-examples) | The same Compose and Espresso tests on the JVM and on a device, where Robolectric gives another answer, UI Automator |
| 13.3 | [`part-13-testing/ch03-hilt`](part-13-testing/ch03-hilt) | Hilt in tests: a web server for all tests, a clock for one class |
| 13.3 | [`part-13-testing/ch03-robot-start`](part-13-testing/ch03-robot-start) | 🛠️ Lab: starter code |
| 13.3 | [`part-13-testing/ch03-robot-solution`](part-13-testing/ch03-robot-solution) | 🛠️ Lab: finished |
| 13.4 | [`part-13-testing/ch04-roborazzi`](part-13-testing/ch04-roborazzi) | One card, five screenshots with Roborazzi |
| 13.4 | [`part-13-testing/ch04-paparazzi`](part-13-testing/ch04-paparazzi) | The same card with Paparazzi |
| 13.4 | [`part-13-testing/ch04-previews`](part-13-testing/ch04-previews) | The same card, from its previews |
| 13.4 | [`part-13-testing/ch04-twins-start`](part-13-testing/ch04-twins-start) | 🛠️ Lab: starter code |
| 13.4 | [`part-13-testing/ch04-twins-solution`](part-13-testing/ch04-twins-solution) | 🛠️ Lab: finished |
| 13.5 | [`part-13-testing/ch05-examples`](part-13-testing/ch05-examples) | Reasons for flaky tests, the odds, affected modules, a contract check, mutation testing |
| 13.5 | [`part-13-testing/ch05-orders`](part-13-testing/ch05-orders) | A module that brings its own fake, as a test fixture |
| 13.5 | [`part-13-testing/ch05-checkout`](part-13-testing/ch05-checkout) | A module that uses that fake |
| 13.5 | [`part-13-testing/ch05-office-start`](part-13-testing/ch05-office-start) | 🛠️ Lab: starter code |
| 13.5 | [`part-13-testing/ch05-office-solution`](part-13-testing/ch05-office-solution) | 🛠️ Lab: finished |
| 14.1 | [`part-14-performance/playground`](part-14-performance/playground) | One app for the whole part: a feed that stutters, a slow bakery, frames that are late for three different reasons, a leak, ANRs, crashes in Kotlin and C, a phone that profiles itself |
| 14.1 | [`part-14-performance/macrobenchmark`](part-14-performance/macrobenchmark) | Start time and scrolling, measured from outside. Also creates the Baseline Profile and the Startup Profile |
| 14.1 | [`part-14-performance/microbenchmark`](part-14-performance/microbenchmark) | What does a coroutine cost? And a new formatter every time? |
| 14.1 | [`part-14-performance/ch01-camera-start`](part-14-performance/ch01-camera-start) | 🛠️ Lab: starter code |
| 14.1 | [`part-14-performance/ch01-camera-solution`](part-14-performance/ch01-camera-solution) | 🛠️ Lab: finished |
| 14.2 | [`part-14-performance/ch02-opening-start`](part-14-performance/ch02-opening-start) | 🛠️ Lab: starter code |
| 14.2 | [`part-14-performance/ch02-opening-solution`](part-14-performance/ch02-opening-solution) | 🛠️ Lab: finished |
| 14.3 | [`part-14-performance/ch03-court-start`](part-14-performance/ch03-court-start) | 🛠️ Lab: starter code |
| 14.3 | [`part-14-performance/ch03-court-solution`](part-14-performance/ch03-court-solution) | 🛠️ Lab: finished |
| 14.4 | [`part-14-performance/ch04-balloons-start`](part-14-performance/ch04-balloons-start) | 🛠️ Lab: starter code |
| 14.4 | [`part-14-performance/ch04-balloons-solution`](part-14-performance/ch04-balloons-solution) | 🛠️ Lab: finished |
| 14.5 | [`part-14-performance/ch05-traffic-start`](part-14-performance/ch05-traffic-start) | 🛠️ Lab: starter code |
| 14.5 | [`part-14-performance/ch05-traffic-solution`](part-14-performance/ch05-traffic-solution) | 🛠️ Lab: finished |
| 14.6 | [`part-14-performance/ch06-doctor-start`](part-14-performance/ch06-doctor-start) | 🛠️ Lab: starter code |
| 14.6 | [`part-14-performance/ch06-doctor-solution`](part-14-performance/ch06-doctor-solution) | 🛠️ Lab: finished |
| 14.7 | [`part-14-performance/ch07-courier-start`](part-14-performance/ch07-courier-start) | 🛠️ Lab: starter code |
| 14.7 | [`part-14-performance/ch07-courier-solution`](part-14-performance/ch07-courier-solution) | 🛠️ Lab: finished |
| 14.8 | [`part-14-performance/ch08-scale-start`](part-14-performance/ch08-scale-start) | 🛠️ Lab: starter code |
| 14.8 | [`part-14-performance/ch08-scale-solution`](part-14-performance/ch08-scale-solution) | 🛠️ Lab: finished |
| 14.9 | [`part-14-performance/ch09-budget-start`](part-14-performance/ch09-budget-start) | 🛠️ Lab: starter code |
| 14.9 | [`part-14-performance/ch09-budget-solution`](part-14-performance/ch09-budget-solution) | 🛠️ Lab: finished |
| 15.1 | [`part-15-security/ch01-burglar-start`](part-15-security/ch01-burglar-start) | 🛠️ Lab: starter code |
| 15.1 | [`part-15-security/ch01-burglar-solution`](part-15-security/ch01-burglar-solution) | 🛠️ Lab: finished |
| 15.2 | [`part-15-security/playground`](part-15-security/playground) | One app for the whole part: Keystore keys, an encrypted session in DataStore, a transfer that you sign with your fingerprint, Play Integrity, two WebView bridges, and a door that opens for everybody |
| 15.2 | [`part-15-security/ch02-vault-start`](part-15-security/ch02-vault-start) | 🛠️ Lab: starter code |
| 15.2 | [`part-15-security/ch02-vault-solution`](part-15-security/ch02-vault-solution) | 🛠️ Lab: finished |
| 15.3 | [`part-15-security/ch03-examples`](part-15-security/ch03-examples) | Real TLS handshakes: a proxy without and with an installed certificate, pins, and a new key that locks out your own customers |
| 15.3 | [`part-15-security/ch03-locksmith-start`](part-15-security/ch03-locksmith-start) | 🛠️ Lab: starter code |
| 15.3 | [`part-15-security/ch03-locksmith-solution`](part-15-security/ch03-locksmith-solution) | 🛠️ Lab: finished |
| 15.4 | [`part-15-security/ch04-doorkeeper-start`](part-15-security/ch04-doorkeeper-start) | 🛠️ Lab: starter code |
| 15.4 | [`part-15-security/ch04-doorkeeper-solution`](part-15-security/ch04-doorkeeper-solution) | 🛠️ Lab: finished |
| 15.5 | [`part-15-security/neighbour`](part-15-security/neighbour) | An app without a single permission that tries the doors of the playground and the bank |
| 15.5 | [`part-15-security/ch05-porter-start`](part-15-security/ch05-porter-start) | 🛠️ Lab: starter code |
| 15.5 | [`part-15-security/ch05-porter-solution`](part-15-security/ch05-porter-solution) | 🛠️ Lab: finished |
| 15.6 | [`part-15-security/ch06-consent-start`](part-15-security/ch06-consent-start) | 🛠️ Lab: starter code |
| 15.6 | [`part-15-security/ch06-consent-solution`](part-15-security/ch06-consent-solution) | 🛠️ Lab: finished |
| 15.7 | [`part-15-security/ch07-bank-start`](part-15-security/ch07-bank-start) | 🛠️ Lab: starter code. 🧀 Insecure on purpose, with ten holes. Never copy anything from here |
| 15.7 | [`part-15-security/ch07-bank-solution`](part-15-security/ch07-bank-solution) | 🛠️ Lab: finished |
| 16.1 | [`part-16-build/ch01-examples`](part-16-build/ch01-examples) | Phases, lazy tasks, inputs and outputs, version conflicts, and `buildSrc`, each checked with a real Gradle build |
| 16.1 | [`part-16-build/ch01-elephant-start`](part-16-build/ch01-elephant-start) | 🛠️ Lab: starter code |
| 16.1 | [`part-16-build/ch01-elephant-solution`](part-16-build/ch01-elephant-solution) | 🛠️ Lab: finished |
| 16.2 | [`part-16-build/ch02-examples`](part-16-build/ch02-examples) | Flavors, build types, source sets, and the variant API of AGP 9 |
| 16.2 | [`part-16-build/ch02-wardrobe-start`](part-16-build/ch02-wardrobe-start) | 🛠️ Lab: starter code |
| 16.2 | [`part-16-build/ch02-wardrobe-solution`](part-16-build/ch02-wardrobe-solution) | 🛠️ Lab: finished |
| 16.3 | [`part-16-build/ch03-consultant`](part-16-build/ch03-consultant) | Runs the real R8 on small programs, without a device. Used by the examples and the lab |
| 16.3 | [`part-16-build/ch03-examples`](part-16-build/ch03-examples) | What R8 removes, renames, and breaks, as tests |
| 16.3 | [`part-16-build/ch03-app`](part-16-build/ch03-app) | A small release app with a crash to retrace. The commands are in `ShopActivity.kt` |
| 16.3 | [`part-16-build/ch03-loft-start`](part-16-build/ch03-loft-start) | 🛠️ Lab: starter code |
| 16.3 | [`part-16-build/ch03-loft-solution`](part-16-build/ch03-loft-solution) | 🛠️ Lab: finished |
| 16.4 | [`part-16-build/ch04-examples`](part-16-build/ch04-examples) | Configuration cache, build cache, workers, and compile avoidance as tests |
| 16.4 | [`part-16-build/ch04-snail-start`](part-16-build/ch04-snail-start) | 🛠️ Lab: starter code |
| 16.4 | [`part-16-build/ch04-snail-solution`](part-16-build/ch04-snail-solution) | 🛠️ Lab: finished |
| 16.5 | [`part-16-build/ch05-lint-rules`](part-16-build/ch05-lint-rules) | Two lint rules of our own, with tests |
| 16.5 | [`part-16-build/ch05-app`](part-16-build/ch05-app) | A module that uses them, with a baseline |
| 16.5 | [`part-16-build/ch05-examples`](part-16-build/ch05-examples) | Konsist tests, and a check of the module graph |
| 16.5 | [`part-16-build/ch05-tools`](part-16-build/ch05-tools) | Spotless, detekt, and Git hooks. A Gradle build of its own |
| 16.5 | [`part-16-build/ch05-bouncer-start`](part-16-build/ch05-bouncer-start) | 🛠️ Lab: starter code |
| 16.5 | [`part-16-build/ch05-bouncer-solution`](part-16-build/ch05-bouncer-solution) | 🛠️ Lab: finished |
| 16.6 | [`part-16-build/ch06-processor`](part-16-build/ch06-processor) | A KSP processor that writes `testOrder(…)`, with tests |
| 16.6 | [`part-16-build/ch06-annotations`](part-16-build/ch06-annotations) | Its annotation |
| 16.6 | [`part-16-build/ch06-consumer`](part-16-build/ch06-consumer) | A module that uses the processor |
| 16.6 | [`part-16-build/ch06-incremental`](part-16-build/ch06-incremental) | What KSP looks at again after a change, and test shards |
| 16.6 | [`part-16-build/ch06-ci`](part-16-build/ch06-ci) | Two example workflows for GitHub Actions. Not active, and never run |
| 16.6 | [`part-16-build/ch06-postoffice-annotations`](part-16-build/ch06-postoffice-annotations) | 🛠️ Lab: the annotation |
| 16.6 | [`part-16-build/ch06-postoffice-start`](part-16-build/ch06-postoffice-start) | 🛠️ Lab: starter code |
| 16.6 | [`part-16-build/ch06-postoffice-solution`](part-16-build/ch06-postoffice-solution) | 🛠️ Lab: finished |
| 16 | [`part-16-build/testkit`](part-16-build/testkit) | A small helper that creates a project in a temporary folder and runs Gradle on it |
| 17.1 | [`part-17-shipping/ch01-examples`](part-17-shipping/ch01-examples) | A small model of a track: percentages, halt, and version codes |
| 17.1 | [`part-17-shipping/ch01-captain-start`](part-17-shipping/ch01-captain-start) | 🛠️ Lab: starter code |
| 17.1 | [`part-17-shipping/ch01-captain-solution`](part-17-shipping/ch01-captain-solution) | 🛠️ Lab: finished |
| 17.2 | [`part-17-shipping/ch02-examples`](part-17-shipping/ch02-examples) | In-app updates and reviews, tested with the fakes of the libraries |
| 17.2 | [`part-17-shipping/ch02-app`](part-17-shipping/ch02-app) | An app that loads a module on demand. `installLikePlay` tries it on an emulator |
| 17.2 | [`part-17-shipping/ch02_scanner`](part-17-shipping/ch02_scanner) | The module that comes later |
| 17.2 | [`part-17-shipping/ch02-gate-start`](part-17-shipping/ch02-gate-start) | 🛠️ Lab: starter code |
| 17.2 | [`part-17-shipping/ch02-gate-solution`](part-17-shipping/ch02-gate-solution) | 🛠️ Lab: finished |
| 17.3 | [`part-17-shipping/ch03-examples`](part-17-shipping/ch03-examples) | Typed flags, snapshots, best-before dates, and a generator for all pairs |
| 17.3 | [`part-17-shipping/ch03-fusebox-start`](part-17-shipping/ch03-fusebox-start) | 🛠️ Lab: starter code |
| 17.3 | [`part-17-shipping/ch03-fusebox-solution`](part-17-shipping/ch03-fusebox-solution) | 🛠️ Lab: finished |
| 17.4 | [`part-17-shipping/ch04-examples`](part-17-shipping/ch04-examples) | What old apps do with new answers, the long tail, and a timetable |
| 17.4 | [`part-17-shipping/ch04-museum-start`](part-17-shipping/ch04-museum-start) | 🛠️ Lab: starter code |
| 17.4 | [`part-17-shipping/ch04-museum-solution`](part-17-shipping/ch04-museum-solution) | 🛠️ Lab: finished |
| 17.5 | [`part-17-shipping/ch05-examples`](part-17-shipping/ch05-examples) | Bucketing, sample ratio mismatch, peeking, and sampling, as simulations |
| 17.5 | [`part-17-shipping/ch05-switchboard-start`](part-17-shipping/ch05-switchboard-start) | 🛠️ Lab: starter code |
| 17.5 | [`part-17-shipping/ch05-switchboard-solution`](part-17-shipping/ch05-switchboard-solution) | 🛠️ Lab: finished |
| 17.6 | [`part-17-shipping/ch06-examples`](part-17-shipping/ch06-examples) | The app's side of a purchase with the Play Billing Library |
| 17.6 | [`part-17-shipping/ch06-cashier-start`](part-17-shipping/ch06-cashier-start) | 🛠️ Lab: starter code |
| 17.6 | [`part-17-shipping/ch06-cashier-solution`](part-17-shipping/ch06-cashier-solution) | 🛠️ Lab: finished |
| 18.1 | [`part-18-sdk/ch01-examples`](part-18-sdk/ch01-examples) | A scale for libraries: with and without R8 |
| 18.1 | [`part-18-sdk/ch01-shelter-start`](part-18-sdk/ch01-shelter-start) | 🛠️ Lab: starter code |
| 18.1 | [`part-18-sdk/ch01-shelter-solution`](part-18-sdk/ch01-shelter-solution) | 🛠️ Lab: finished |
| 18.2 | [`part-18-sdk/ch02-sdk`](part-18-sdk/ch02-sdk) | PayKit, a small payments SDK with explicit API mode, a checked API file, and a test in Java |
| 18.2 | [`part-18-sdk/ch02-compat`](part-18-sdk/ch02-compat) | 17 changes to a library, tried with an old app and with a new one |
| 18.2 | [`part-18-sdk/ch02-guest-start`](part-18-sdk/ch02-guest-start) | 🛠️ Lab: starter code |
| 18.2 | [`part-18-sdk/ch02-guest-solution`](part-18-sdk/ch02-guest-solution) | 🛠️ Lab: finished |
| 18.3 | [`part-18-sdk/ch03-parcel`](part-18-sdk/ch03-parcel) | An Android library that is published into a folder |
| 18.3 | [`part-18-sdk/ch03-bom`](part-18-sdk/ch03-bom) | Its BOM |
| 18.3 | [`part-18-sdk/ch03-app`](part-18-sdk/ch03-app) | Two apps that use it: one trusts its manifest, the other one reads it first |
| 18.3 | [`part-18-sdk/ch03-examples`](part-18-sdk/ch03-examples) | Opens the AAR, the POM, and the merged manifests |
| 18.3 | [`part-18-sdk/ch03-stowaway`](part-18-sdk/ch03-stowaway) | Gson under another name (relocation) |
| 18.3 | [`part-18-sdk/ch03-stamp-start`](part-18-sdk/ch03-stamp-start) | 🛠️ Lab: starter code |
| 18.3 | [`part-18-sdk/ch03-stamp-solution`](part-18-sdk/ch03-stamp-solution) | 🛠️ Lab: finished |
| 18.4 | [`part-18-sdk/ch04-repos`](part-18-sdk/ch04-repos) | Four small repositories in one folder. `play.sh` plays their week |
| 18.4 | [`part-18-sdk/ch04-tower-start`](part-18-sdk/ch04-tower-start) | 🛠️ Lab: starter code |
| 18.4 | [`part-18-sdk/ch04-tower-solution`](part-18-sdk/ch04-tower-solution) | 🛠️ Lab: finished |
| 18.5 | [`part-18-sdk/ch05-scale`](part-18-sdk/ch05-scale) | The same app without an SDK, with it, and with broad keep rules. Run `weigh` |
| 18.5 | [`part-18-sdk/ch05-examples`](part-18-sdk/ch05-examples) | Which combinations of versions to test |
| 18.5 | [`part-18-sdk/ch05-diary-start`](part-18-sdk/ch05-diary-start) | 🛠️ Lab: starter code |
| 18.5 | [`part-18-sdk/ch05-diary-solution`](part-18-sdk/ch05-diary-solution) | 🛠️ Lab: finished |
| 19.1 | [`part-19-kmp/ch01-shared`](part-19-kmp/ch01-shared) | Prices, Ktor, and price formats in shared code, tested on the JVM, Android, and the iPhone simulator |
| 19.1 | [`part-19-kmp/ch01-room`](part-19-kmp/ch01-room) | A Room 3 database on the JVM and the iPhone simulator |
| 19.1 | [`part-19-kmp/ch01-bill-start`](part-19-kmp/ch01-bill-start) | 🛠️ Lab: starter code |
| 19.1 | [`part-19-kmp/ch01-bill-solution`](part-19-kmp/ch01-bill-solution) | 🛠️ Lab: finished |
| 19.2 | [`part-19-kmp/ch02-bridge`](part-19-kmp/ch02-bridge) | Shared code seen from Swift. `./run.sh` needs a Mac with Xcode |
| 19.2 | [`part-19-kmp/ch02-skie`](part-19-kmp/ch02-skie) | The same with SKIE |
| 19.2 | [`part-19-kmp/ch02-screen`](part-19-kmp/ch02-screen) | A shared Compose card in a small SwiftUI app. `./run.sh` starts it |
| 19.2 | [`part-19-kmp/ch02-front-door-start`](part-19-kmp/ch02-front-door-start) | 🛠️ Lab: starter code |
| 19.2 | [`part-19-kmp/ch02-front-door-solution`](part-19-kmp/ch02-front-door-solution) | 🛠️ Lab: finished |
| 19.3 | [`part-19-kmp/ch03-examples`](part-19-kmp/ch03-examples) | A scorecard that shows how shaky it is, and what sharing saves |
| 19.3 | [`part-19-kmp/ch03-pilot-start`](part-19-kmp/ch03-pilot-start) | 🛠️ Lab: starter code |
| 19.3 | [`part-19-kmp/ch03-pilot-solution`](part-19-kmp/ch03-pilot-solution) | 🛠️ Lab: finished |
| 20.1 | [`part-20-ai/ch01-android`](part-20-ai/ch01-android) | Text recognition, Gemini Nano, Firebase AI Logic, and LiteRT-LM. The tests need a phone or an emulator |
| 20.1 | [`part-20-ai/ch01-examples`](part-20-ai/ch01-examples) | Checking answers, permissions for a model, costs, and evals |
| 20.1 | [`part-20-ai/ch01-companion-start`](part-20-ai/ch01-companion-start) | 🛠️ Lab: starter code |
| 20.1 | [`part-20-ai/ch01-companion-solution`](part-20-ai/ch01-companion-solution) | 🛠️ Lab: finished |
| 20.2 | [`part-20-ai/ch02-examples`](part-20-ai/ch02-examples) | A draft and its review, a cache that loads twice, and honest numbers |
| 20.2 | [`part-20-ai/ch02-traps-start`](part-20-ai/ch02-traps-start) | 🛠️ Lab: starter code |
| 20.2 | [`part-20-ai/ch02-traps-solution`](part-20-ai/ch02-traps-solution) | 🛠️ Lab: finished |
| 21.1 | [`part-21-system-design/ch01-examples`](part-21-system-design/ch01-examples) | Estimates on a napkin: data per day, memory for pictures, requests per second |
| 21.2 | [`part-21-system-design/ch02-examples`](part-21-system-design/ch02-examples) | Pages with a cursor, and functions that choose a transport and a background worker |
| 21.3 | [`part-21-system-design/ch03-examples`](part-21-system-design/ch03-examples) | What to load ahead, and counting which posts were seen |
| 21.3 | [`part-21-system-design/ch03-feed-start`](part-21-system-design/ch03-feed-start) | 🛠️ Lab: starter code |
| 21.3 | [`part-21-system-design/ch03-feed-solution`](part-21-system-design/ch03-feed-solution) | 🛠️ Lab: finished |
| 21.4 | [`part-21-system-design/ch04-examples`](part-21-system-design/ch04-examples) | Receipts with "up to", and the idea of the ratchet |
| 21.4 | [`part-21-system-design/ch04-postoffice-start`](part-21-system-design/ch04-postoffice-start) | 🛠️ Lab: starter code |
| 21.4 | [`part-21-system-design/ch04-postoffice-solution`](part-21-system-design/ch04-postoffice-solution) | 🛠️ Lab: finished |
| 21.5 | [`part-21-system-design/ch05-examples`](part-21-system-design/ch05-examples) | The preload plan, and a pool of three players |
| 21.6 | [`part-21-system-design/ch06-examples`](part-21-system-design/ch06-examples) | The car that glides, and the rhythm of positions |
| 21.6 | [`part-21-system-design/ch06-trip-start`](part-21-system-design/ch06-trip-start) | 🛠️ Lab: starter code |
| 21.6 | [`part-21-system-design/ch06-trip-solution`](part-21-system-design/ch06-trip-solution) | 🛠️ Lab: finished |
| 21.7 | [`part-21-system-design/ch07-examples`](part-21-system-design/ch07-examples) | Merging two carts, and prices that changed |
| 21.7 | [`part-21-system-design/ch07-payonce-start`](part-21-system-design/ch07-payonce-start) | 🛠️ Lab: starter code |
| 21.7 | [`part-21-system-design/ch07-payonce-solution`](part-21-system-design/ch07-payonce-solution) | 🛠️ Lab: finished |
| 21.8 | [`part-21-system-design/ch08-examples`](part-21-system-design/ch08-examples) | A small text CRDT, and merging by paragraphs |
| 21.9 | [`part-21-system-design/ch09-examples`](part-21-system-design/ch09-examples) | The newest price per symbol, alarms, and limits |
| 21.10 | [`part-21-system-design/ch10-examples`](part-21-system-design/ch10-examples) | A resumable upload, and when a photo is safe |
| 21.11 | [`part-21-system-design/ch11-examples`](part-21-system-design/ch11-examples) | Licenses, progress across devices, and tidying up |
| 21.12 | [`part-21-system-design/ch12-examples`](part-21-system-design/ch12-examples) | A pipeline with places to plug something in |
| 21.12 | [`part-21-system-design/ch12-sharing-start`](part-21-system-design/ch12-sharing-start) | 🛠️ Lab: starter code |
| 21.12 | [`part-21-system-design/ch12-sharing-solution`](part-21-system-design/ch12-sharing-solution) | 🛠️ Lab: finished |
| 21.13 | [`part-21-system-design/ch13-examples`](part-21-system-design/ch13-examples) | When to send, and what the server can say |
| 21.13 | [`part-21-system-design/ch13-blackbox-start`](part-21-system-design/ch13-blackbox-start) | 🛠️ Lab: starter code |
| 21.13 | [`part-21-system-design/ch13-blackbox-solution`](part-21-system-design/ch13-blackbox-solution) | 🛠️ Lab: finished |
| 21.14 | [`part-21-system-design/ch14-examples`](part-21-system-design/ch14-examples) | Groups by hash, and answers that stay frozen |
| 21.15 | [`part-21-system-design/ch15-examples`](part-21-system-design/ch15-examples) | A queue with limits, and `If-Range` |
| 21.16 | [`part-21-system-design/ch16-examples`](part-21-system-design/ch16-examples) | Blocks, a catalog, and a cleaner for unknown ones |
| 21.17 | [`part-21-system-design/ch17-examples`](part-21-system-design/ch17-examples) | Who's affected by a change, forbidden arrows, mini apps |
| 22.1 | [`part-22-coding-interviews/ch01-examples`](part-22-coding-interviews/ch01-examples) | The 14 patterns, problems from real apps, and Kotlin traps. The 120-problem list is in `SIDE-QUEST.md` |
| 22.1 | [`part-22-coding-interviews/ch01-plain-start`](part-22-coding-interviews/ch01-plain-start) | 🛠️ Lab: starter code |
| 22.1 | [`part-22-coding-interviews/ch01-plain-solution`](part-22-coding-interviews/ch01-plain-solution) | 🛠️ Lab: finished |
| 22.2 | [`part-22-coding-interviews/ch02-examples`](part-22-coding-interviews/ch02-examples) | Cache with expiry, rate limiter, retry, blocking queue, small HandlerThread, a lock tree without a big lock, and coroutine versions |
| 22.2 | [`part-22-coding-interviews/ch02-locktree-start`](part-22-coding-interviews/ch02-locktree-start) | 🛠️ Lab: starter code |
| 22.2 | [`part-22-coding-interviews/ch02-locktree-solution`](part-22-coding-interviews/ch02-locktree-solution) | 🛠️ Lab: finished |
| 22.3 | [`part-22-coding-interviews/ch03-examples`](part-22-coding-interviews/ch03-examples) | Splitwise, tic-tac-toe, snakes and ladders, elevator, notifications, calendar |
| 22.3 | [`part-22-coding-interviews/ch03-parking-start`](part-22-coding-interviews/ch03-parking-start) | 🛠️ Lab: starter code |
| 22.3 | [`part-22-coding-interviews/ch03-parking-solution`](part-22-coding-interviews/ch03-parking-solution) | 🛠️ Lab: finished |
| 22.4 | [`part-22-coding-interviews/ch04-drills-start`](part-22-coding-interviews/ch04-drills-start) | 🛠️ Lab: four app drills, starter code |
| 22.4 | [`part-22-coding-interviews/ch04-drills-solution`](part-22-coding-interviews/ch04-drills-solution) | 🛠️ Lab: finished, with a grading sheet in `RUBRIC.md` |
| 22.5 | [`part-22-coding-interviews/ch05-pocket-start`](part-22-coding-interviews/ch05-pocket-start) | 🛠️ Lab: a rejected take-home |
| 22.5 | [`part-22-coding-interviews/ch05-pocket-solution`](part-22-coding-interviews/ch05-pocket-solution) | 🛠️ Lab: repaired, with a review and a README that sells |
| 22.6 | [`part-22-coding-interviews/ch06-gauntlet-start`](part-22-coding-interviews/ch06-gauntlet-start) | 🛠️ Lab: 15 pull requests, 14 with a bug |
| 22.6 | [`part-22-coding-interviews/ch06-gauntlet-solution`](part-22-coding-interviews/ch06-gauntlet-solution) | 🛠️ Lab: repaired, with `ANSWERS.md` |
| 22.7 | [`part-22-coding-interviews/ch07-examples`](part-22-coding-interviews/ch07-examples) | A draft that passes its tests and is still wrong, and comparing interviewers |
| 22.7 | [`part-22-coding-interviews/ch07-kiosk-start`](part-22-coding-interviews/ch07-kiosk-start) | 🛠️ Lab: starter code |
| 22.7 | [`part-22-coding-interviews/ch07-kiosk-solution`](part-22-coding-interviews/ch07-kiosk-solution) | 🛠️ Lab: finished |

Run one module's tests with `./gradlew :part-01-kotlin-jvm:ch01-util-zoo-solution:test`.
