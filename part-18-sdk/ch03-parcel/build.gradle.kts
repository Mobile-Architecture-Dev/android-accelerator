plugins {
    alias(libs.plugins.android.library)
    `maven-publish`
}

group = "com.example.parcel"
version = "2.4.0"

android {
    namespace = "com.androidaccelerator.p18.parcel"
    compileSdk { version = release(37) }
    resourcePrefix = "parcel_" // Lint complains about names without it.
    defaultConfig {
        minSdk = 23
        consumerProguardFiles("consumer-rules.pro")
        aarMetadata { minCompileSdk = 35 } // Otherwise, AGP 9 demands our own compileSdk from every app.
    }
    publishing { singleVariant("release") { withSourcesJar() } }
}

dependencies {
    api(libs.coroutines.core)      // Flow is in our public functions, so apps have to see it.
    implementation(libs.gson)      // Nobody's business.
}

publishing {
    publications {
        register<MavenPublication>("release") {
            artifactId = "parcel"
            afterEvaluate { from(components["release"]) }
            pom {
                name = "Parcel"
                description = "Tracks parcels. An example from a course."
                url = "https://github.com/Mobile-Architecture-Dev/android-accelerator"
                licenses { license { name = "Apache-2.0"; url = "https://www.apache.org/licenses/LICENSE-2.0.txt" } }
            }
        }
    }
    repositories { maven { name = "shelf"; url = uri(layout.buildDirectory.dir("shelf")) } } // A folder is a repository, too.
}
