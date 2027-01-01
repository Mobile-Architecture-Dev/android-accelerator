pluginManagement { repositories { gradlePluginPortal(); mavenCentral() } }
dependencyResolutionManagement {
    repositories {
        maven(url = uri("../shelf")) { content { includeGroup("com.example.city") } } // Our "Artifactory" is a folder.
        mavenCentral()
    }
}
rootProject.name = "maps"
