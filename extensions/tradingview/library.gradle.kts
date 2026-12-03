val catalog = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    defaultConfig {
        buildConfigField("String", "BUNDLE_VERSION", "\"${project.version}\"")
    }

    buildFeatures {
        buildConfig = true
    }
}

dependencies {
    add("compileOnly", catalog.findLibrary("androidx-webkit").get())
    add("compileOnly", project(":extensions:shared"))
    add("testImplementation", project(":extensions:shared"))
    add("testImplementation", testFixtures(project(":extensions:shared")))
}
