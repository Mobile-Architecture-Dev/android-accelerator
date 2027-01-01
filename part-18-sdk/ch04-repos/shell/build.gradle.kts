plugins {
    kotlin("jvm") version "2.4.21"
    application
}

group = "com.example.city"
version = "8.0"

dependencies {
    implementation("com.example.city:pay:${providers.gradleProperty("pay").getOrElse("1.0")}")
    implementation("com.example.city:maps:1.0")
}

application { mainClass = "com.example.city.shell.MainKt" }
