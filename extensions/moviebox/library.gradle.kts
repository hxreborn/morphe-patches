val catalog = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")
val okhttpVersion = catalog.findVersion("okhttp").get().requiredVersion

extra["extensionCheckstyleSources"] = files("src/main/java", "src/test/java")

dependencies {
    add("compileOnly", project(":extensions:shared"))
    add("compileOnly", catalog.findLibrary("morphe-extensions-library").get())
    add("testImplementation", project(":extensions:shared"))
    add("testImplementation", catalog.findLibrary("morphe-extensions-library").get())
    add("testImplementation", testFixtures(project(":extensions:shared")))
    add("testImplementation", catalog.findLibrary("assertj-core").get())
    add("testImplementation", "com.squareup.okhttp3:okhttp-jvm:$okhttpVersion")
}

tasks.withType<Test>().configureEach {
    val hosts = layout.projectDirectory.file("src/test/hosts").asFile
    inputs.file(hosts)
    systemProperty("jdk.net.hosts.file", hosts.path)
}

val android = extensions.getByType<com.android.build.api.dsl.LibraryExtension>()
val sdkComponents = extensions.getByType<com.android.build.api.variant.LibraryAndroidComponentsExtension>().sdkComponents

tasks.register<Exec>("checkMovieBoxApiLevel") {
    val javac = tasks.named<JavaCompile>("compileReleaseJavaWithJavac")
    val classes = javac.flatMap { it.destinationDirectory }
    val sources = layout.projectDirectory.dir("src/main/java")
    val apiVersions = sdkComponents.sdkDirectory.map { it.file("platforms/android-${android.compileSdk}/data/api-versions.xml") }
    val checker = rootProject.file(".github/scripts/checks/check_android_api_level.py")
    dependsOn(javac)
    inputs.file(checker)
    inputs.file(apiVersions)
    inputs.dir(classes)
    inputs.dir(sources)
    commandLine(
        "python3",
        checker.path,
        android.defaultConfig.minSdk.toString(),
        apiVersions.get().asFile.path,
        classes.get().asFile.path,
        sources.asFile.path,
    )
}
