pluginManagement {
    includeBuild("build-logic")
}

rootProject.name = "snail"

include("core", "network", "profile", "checkout", "app")

// The cache of the team. In real life, that's a server.
buildCache { local { directory = file("../team-cache") } }
