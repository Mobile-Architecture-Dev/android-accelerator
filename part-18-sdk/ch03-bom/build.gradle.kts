plugins {
    `java-platform`
    `maven-publish`
}

group = "com.example.parcel"
version = "2027.01.00"

dependencies {
    constraints {
        api("com.example.parcel:parcel:2.4.0")
        api("com.example.parcel:parcel-map:1.9.2")
    }
}

publishing {
    publications { register<MavenPublication>("bom") { artifactId = "parcel-bom"; from(components["javaPlatform"]) } }
    repositories { maven { name = "shelf"; url = uri(layout.buildDirectory.dir("shelf")) } }
}
