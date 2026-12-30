# Formatter and detekt, in a build of their own

This folder is a separate small Gradle build, so that its deliberately ugly `Basket.kt` doesn't disturb the course build.

    cd part-16-build/ch05-tools
    ../../gradlew spotlessCheck   # red: the file is not formatted
    ../../gradlew spotlessApply   # fixes what a machine can fix
    ../../gradlew detekt          # red: things that need a human

`hooks/` has a pre-commit and a pre-push hook. Try them in a repository of yours with
`git config core.hooksPath hooks`.
