pluginManagement { repositories { gradlePluginPortal(); mavenCentral() } }
dependencyResolutionManagement {
    repositories {
        maven(url = uri("../shelf")) { content { includeGroup("com.example.city") } } // Our "Artifactory" is a folder.
        mavenCentral()
    }
}
rootProject.name = "shell"

// ./gradlew run -Plocal=pay,maps takes these from the folders next door instead of the shelf.
val local = providers.gradleProperty("local").orNull?.split(",").orEmpty()
local.forEach { includeBuild("../$it") }
