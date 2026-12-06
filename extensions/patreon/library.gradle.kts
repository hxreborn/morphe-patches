val catalog = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    add("compileOnly", project(":extensions:shared"))
    add("compileOnly", catalog.findLibrary("androidx-annotation").get())
    add("testImplementation", project(":extensions:shared"))
    add("testImplementation", testFixtures(project(":extensions:shared")))
}
