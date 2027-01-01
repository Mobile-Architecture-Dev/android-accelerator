plugins {
    kotlin("jvm") version "2.4.21"
    `maven-publish`
}

group = "com.example.city"
version = providers.gradleProperty("release").getOrElse("1.0")

dependencies {
    api("com.example.city:net:${providers.gradleProperty("net").getOrElse("1.0")}")
}

publishing {
    publications { register<MavenPublication>("main") { from(components["java"]) } }
    repositories { maven { name = "shelf"; url = uri("../shelf") } }
}
