val catalog = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")

dependencies {
    add("compileOnly", catalog.findLibrary("kotlin-stdlib").get())
    add("testImplementation", catalog.findLibrary("kotlin-stdlib").get())
}
