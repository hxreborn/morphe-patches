val catalog = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    add("compileOnly", catalog.findLibrary("okhttp").get())
    add("testImplementation", catalog.findLibrary("okhttp").get())
}

tasks.named { it.startsWith("check") && it.endsWith("AarMetadata") }.configureEach {
    enabled = false
}
