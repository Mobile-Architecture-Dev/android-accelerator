plugins {
    kotlin("jvm") version "2.4.21"
    id("com.diffplug.spotless") version "8.12.0"
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
}

spotless {
    kotlin {
        target("src/**/*.kt")
        ktlint("1.8.0")
    }
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom("detekt.yml") // Only the lines where this team disagrees with the default
}
