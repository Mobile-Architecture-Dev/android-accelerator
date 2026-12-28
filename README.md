# The Android Career Accelerator: course code

Code for the course *The Android Career Accelerator*: the labs, and runnable versions of the chapter examples. Every example that a chapter calls broken has a test that shows it breaking.

## Get started

```bash
git clone https://github.com/Mobile-Architecture-Dev/android-accelerator.git
cd android-accelerator
./gradlew build
```

You need JDK 17 or newer and the Android SDK. Android Studio brings both. If the build asks for a missing SDK platform, install it in the SDK Manager. `main` always builds, and it contains the finished labs.

## Do a lab

Each lab has two branches:

| Branch | Contains |
|---|---|
| `pXX-chYY-lab-start` | The starter code |
| `pXX-chYY-lab-solution` | The finished lab |

```bash
git switch p01-ch01-lab-start
git switch -c my-p01-ch01          # work on your own branch
git diff origin/p01-ch01-lab-solution     # compare when you're done
```

## What's inside

| Chapter | Folder | What it is |
|---|---|---|
| 0.1 | [`part-00-orientation/ch01-adb-scripts`](part-00-orientation/ch01-adb-scripts) | Script that checks a screen survives process death |
| 0.2 | [`part-00-orientation/ch02-search-presenter`](part-00-orientation/ch02-search-presenter) | The search race condition, broken and fixed |
| 0.3 | [`part-00-orientation/ch03-ecosystem-app`](part-00-orientation/ch03-ecosystem-app) | Small app: Compose BOM, AGP 9 setup, minor-release API check |
| 1.1 | [`part-01-kotlin-jvm/ch01-examples`](part-01-kotlin-jvm/ch01-examples) | Kotlin examples, one package per section |
| 1.1 | [`part-01-kotlin-jvm/ch01-fragment-lazy`](part-01-kotlin-jvm/ch01-fragment-lazy) | The Fragment `lazy` trap from 1.1.6 |
| 1.1 | [`part-01-kotlin-jvm/ch01-util-zoo`](part-01-kotlin-jvm/ch01-util-zoo) | 🛠️ Lab: `p01-ch01-lab-start` / `p01-ch01-lab-solution` |
| 3.4 | [`part-03-os-internals/ch04-examples`](part-03-os-internals/ch04-examples) | Handler, `HandlerThread` and idle-handler examples |
| 3.4 | [`part-03-os-internals/ch04-mini-looper`](part-03-os-internals/ch04-mini-looper) | 🛠️ Lab: `p03-ch04-lab-start` / `p03-ch04-lab-solution` |

Run one module's tests with `./gradlew :part-01-kotlin-jvm:ch01-util-zoo:test`.
