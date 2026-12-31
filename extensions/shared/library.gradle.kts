val catalog = rootProject.extensions.getByType<VersionCatalogsExtension>().named("libs")

val generatorSources = "src/generator/java"
val aboutSources = "src/main/java/app/hxreborn/extension/shared/patchesmenu/about"

extensions.configure<com.android.build.api.dsl.LibraryExtension> {
    buildFeatures.buildConfig = true
    testFixtures.enable = true
    lint.ignoreTestFixturesSources = true
    sourceSets.getByName("test").java.srcDir(generatorSources)
}

extra["extensionCheckstyleSources"] = files("src/main/java", "src/testFixtures/java", generatorSources)

dependencies {
    add("compileOnly", catalog.findLibrary("morphe-extensions-library").get())
    add("testFixturesApi", catalog.findLibrary("morphe-extensions-library").get())
    add("testImplementation", catalog.findLibrary("assertj-core").get())
    add("testFixturesImplementation", catalog.findLibrary("robolectric").get())
}

abstract class GenerateLicenseSources : DefaultTask() {

    @get:Classpath
    abstract val generatorClasspath: ConfigurableFileCollection

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val license: RegularFileProperty

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val notice: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @get:Inject
    abstract val execOperations: ExecOperations

    @TaskAction
    fun generate() {
        outputDirectory.get().asFile.deleteRecursively()
        execOperations.javaexec {
            classpath = generatorClasspath
            mainClass.set("app.hxreborn.extension.shared.patchesmenu.about.LicenseSourceWriter")
            args(license.get().asFile.path, notice.get().asFile.path, outputDirectory.get().asFile.path)
        }
    }
}

val compileLicenseSourceWriter = tasks.register<JavaCompile>("compileLicenseSourceWriter") {
    source(generatorSources)
    source(
        listOf("NoticeEntry", "NoticeSection", "ParagraphStyle", "TextParagraph").map { "$aboutSources/$it.java" },
    )
    classpath = files()
    sourceCompatibility = "17"
    targetCompatibility = "17"
    destinationDirectory.set(layout.buildDirectory.dir("licenseSourceWriter/classes"))
}

extensions.getByType<com.android.build.api.variant.LibraryAndroidComponentsExtension>().onVariants { variant ->
    val generate = tasks.register<GenerateLicenseSources>(
        "generate${variant.name.replaceFirstChar { it.uppercase() }}LicenseSources",
    ) {
        generatorClasspath.from(compileLicenseSourceWriter)
        license.set(rootProject.layout.projectDirectory.file("LICENSE"))
        notice.set(rootProject.layout.projectDirectory.file("NOTICE"))
        outputDirectory.set(layout.buildDirectory.dir("generated/licenseSources/${variant.name}"))
    }
    variant.sources.java?.addGeneratedSourceDirectory(generate, GenerateLicenseSources::outputDirectory)
}
