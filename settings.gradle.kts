pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "android-accelerator"

// One folder per Part, one Gradle module per chapter topic or lab.
include(":part-00-orientation:ch02-search-presenter")
include(":part-00-orientation:ch03-ecosystem-app")
include(":part-01-kotlin-jvm:ch01-examples")
include(":part-01-kotlin-jvm:ch01-fragment-lazy")
include(":part-01-kotlin-jvm:ch01-util-zoo-start")
include(":part-01-kotlin-jvm:ch01-util-zoo-solution")
include(":part-01-kotlin-jvm:ch02-examples")
include(":part-01-kotlin-jvm:ch02-event-bus-start")
include(":part-01-kotlin-jvm:ch02-event-bus-solution")
include(":part-01-kotlin-jvm:ch03-examples")
include(":part-01-kotlin-jvm:ch03-bytecode-start")
include(":part-01-kotlin-jvm:ch03-bytecode-solution")
include(":part-01-kotlin-jvm:ch04-examples")
include(":part-01-kotlin-jvm:ch04-upgrade-start")
include(":part-01-kotlin-jvm:ch04-upgrade-solution")
include(":part-01-kotlin-jvm:ch05-examples")
include(":part-01-kotlin-jvm:ch05-counter-start")
include(":part-01-kotlin-jvm:ch05-counter-solution")
include(":part-01-kotlin-jvm:ch06-examples")
include(":part-01-kotlin-jvm:ch06-activity-leaks")
include(":part-01-kotlin-jvm:ch06-leak-watcher-start")
include(":part-01-kotlin-jvm:ch06-leak-watcher-solution")
include(":part-02-coroutines:ch01-examples")
include(":part-02-coroutines:ch01-android-scopes")
include(":part-02-coroutines:ch01-dashboard-start")
include(":part-02-coroutines:ch01-dashboard-solution")
include(":part-02-coroutines:ch02-examples")
include(":part-02-coroutines:ch02-escape-room-start")
include(":part-02-coroutines:ch02-escape-room-solution")
include(":part-02-coroutines:ch03-examples")
include(":part-02-coroutines:ch03-main-dispatcher")
include(":part-02-coroutines:ch03-mini-coroutine-start")
include(":part-02-coroutines:ch03-mini-coroutine-solution")
include(":part-03-os-internals:ch04-examples")
include(":part-03-os-internals:ch04-mini-looper-start")
include(":part-03-os-internals:ch04-mini-looper-solution")
include(":part-02-coroutines:ch04-examples")
include(":part-02-coroutines:ch04-typeahead-start")
include(":part-02-coroutines:ch04-typeahead-solution")
include(":part-02-coroutines:ch05-examples")
include(":part-02-coroutines:ch05-android-collect")
include(":part-02-coroutines:ch05-checkout-start")
include(":part-02-coroutines:ch05-checkout-solution")
include(":part-02-coroutines:ch06-examples")
include(":part-02-coroutines:ch06-single-flight-start")
include(":part-02-coroutines:ch06-single-flight-solution")
include(":part-02-coroutines:ch07-examples")
include(":part-02-coroutines:ch07-search-tests-start")
include(":part-02-coroutines:ch07-search-tests-solution")
include(":part-02-coroutines:ch08-examples")
include(":part-02-coroutines:ch08-strangler-start")
include(":part-02-coroutines:ch08-strangler-solution")
