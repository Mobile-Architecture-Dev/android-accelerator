plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies { testImplementation(kotlin("test")) }

// We publish into folders, and then look at what has arrived there.
val root = layout.projectDirectory.dir("..")
val shelves = mapOf(
    "shelf" to root.dir("ch03-parcel/build/shelf/com/example/parcel/parcel/2.4.0"),
    "bom" to root.dir("ch03-bom/build/shelf/com/example/parcel/parcel-bom/2027.01.00"),
    "trusting" to root.dir("ch03-app/build/intermediates/merged_manifests/trustingDebug"),
    "careful" to root.dir("ch03-app/build/intermediates/merged_manifests/carefulDebug"),
)

tasks.test {
    useJUnitPlatform()
    testLogging { showStandardStreams = true }
    dependsOn(":part-18-sdk:ch03-parcel:publishReleasePublicationToShelfRepository")
    dependsOn(":part-18-sdk:ch03-bom:publishBomPublicationToShelfRepository")
    dependsOn(":part-18-sdk:ch03-app:processTrustingDebugManifest", ":part-18-sdk:ch03-app:processCarefulDebugManifest")
    shelves.forEach { (name, dir) -> inputs.dir(dir); systemProperty(name, dir.asFile.path) }
}
