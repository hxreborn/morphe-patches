val catalog = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    add("compileOnly", project(":extensions:shared"))
    add("compileOnly", catalog.findLibrary("morphe-extensions-library").get())
    add("compileOnly", catalog.findLibrary("okhttp").get())
    add("testImplementation", project(":extensions:shared"))
    add("testImplementation", testFixtures(project(":extensions:shared")))
    add("testImplementation", catalog.findLibrary("morphe-extensions-library").get())
}

tasks.named { it.startsWith("check") && it.endsWith("AarMetadata") }.configureEach {
    enabled = false
}
