import com.android.build.api.dsl.ApplicationExtension
import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.variant.AndroidComponentsExtension

plugins {
    alias(libs.plugins.spotless)
}

spotless {
    val excludedFromHeaders = arrayOf("**/build/**") + providers.fileContents(layout.projectDirectory.file("spotless/header-exempt.txt"))
        .asText.get().lines().filter { it.isNotBlank() }

    kotlin {
        target("patches/**/*.kt")
        targetExclude(*excludedFromHeaders)
        licenseHeaderFile("spotless/copyright-kotlin.txt", "package ")
    }

    java {
        target("extensions/**/*.java", "patches/src/tools/**/*.java")
        targetExclude(*excludedFromHeaders)
        licenseHeaderFile("spotless/copyright-block.txt", "(package|import) ")
    }

    cpp {
        target("extensions/**/*.c", "extensions/**/*.h", "extensions/**/*.cpp")
        targetExclude(*excludedFromHeaders)
        licenseHeaderFile("spotless/copyright-block.txt")
    }

    javascript {
        target(
            "extensions/**/*.js",
            "patches/src/**/*.js",
            "patches/src/**/*.cjs",
            ".github/scripts/**/*.js",
            ".github/scripts/**/*.mjs",
        )
        targetExclude(*excludedFromHeaders)
        licenseHeaderFile("spotless/copyright-block.txt", "(?!/\\*| \\*)")
    }
}

abstract class GenerateWebAssets : DefaultTask() {

    private companion object {
        val LEADING_LICENSE_BLOCK = Regex("""\A/\*.*?SPDX-License-Identifier.*?\*/\n""", RegexOption.DOT_MATCHES_ALL)
    }

    @get:InputDirectory
    abstract val scripts: DirectoryProperty

    @get:Input
    abstract val packageName: Property<String>

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val target = outputDirectory.get().asFile.resolve(packageName.get().replace('.', '/') + "/WebAssets.java")
        target.parentFile.mkdirs()

        val fields = scripts.get().asFile.listFiles { file -> file.extension == "js" }
            .orEmpty()
            .sortedBy { it.name }
            .joinToString("\n\n") { file ->
                val name = file.nameWithoutExtension.uppercase().replace('-', '_')
                val literal = file.readText()
                    .replace(LEADING_LICENSE_BLOCK, "")
                    .replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .lines()
                    .joinToString("\n            + ") { "\"$it\\n\"" }
                "    public static final String $name =\n            $literal;"
            }

        target.writeText(
            """
            |package ${packageName.get()};
            |
            |public final class WebAssets {
            |
            |    private WebAssets() {}
            |
            |$fields
            |}
            |
            """.trimMargin(),
        )
    }
}

val catalog = libs

fun Project.payloadClassesTask() = extra.properties["payloadClassesTask"] as String? ?: "compileReleaseJavaWithJavac"

@Suppress("UNCHECKED_CAST")
fun Project.payloadClassesDirectory() = extra.properties["payloadClassesDir"] as Provider<Directory>?
    ?: provider { tasks.named(payloadClassesTask(), JavaCompile::class.java) }.flatMap { task -> task.flatMap { it.destinationDirectory } }

val extensionProjects = subprojects.filter { it.path.startsWith(":extensions:") }
extensionProjects.filter { it.layout.projectDirectory.file("library.gradle.kts").asFile.isFile }.forEach { library ->
    library.apply(plugin = "com.android.library")
    library.extensions.configure<LibraryExtension> {
        namespace = "app.hxreborn.extension." + library.name.replace("-", "")
        compileSdk = 36
        defaultConfig.minSdk = 23
        compileOptions {
            sourceCompatibility = JavaVersion.VERSION_17
            targetCompatibility = JavaVersion.VERSION_17
        }
    }
    library.apply(from = library.layout.projectDirectory.file("library.gradle.kts"))
    library.extensions.configure<LibraryExtension> {
        if (buildFeatures.buildConfig == true) {
            buildTypes.getByName("debug").buildConfigField("String", "BUNDLE_VERSION", "\"debug\"")
            buildTypes.getByName("release").buildConfigField("String", "BUNDLE_VERSION", "\"${library.version}\"")
        }
    }
}

configure(extensionProjects) {
    val extensionProject = this

    tasks.withType<Test>().configureEach {
        systemProperty("user.timezone", "UTC")
        maxHeapSize = "2g"
        jvmArgs(
            "--add-opens=java.base/java.lang=ALL-UNNAMED",
            "--add-opens=java.base/java.util=ALL-UNNAMED",
            "--add-opens=java.base/java.io=ALL-UNNAMED",
            "--add-opens=java.base/java.net=ALL-UNNAMED",
            "--add-opens=java.base/java.security=ALL-UNNAMED",
            "--add-opens=java.base/java.text=ALL-UNNAMED",
            "--add-opens=java.base/jdk.internal.access=ALL-UNNAMED",
            "--add-opens=java.desktop/java.awt.font=ALL-UNNAMED",
        )
    }

    configurations.matching {
        it.name == "debugRuntimeClasspath" || it.name == "releaseRuntimeClasspath"
    }.configureEach {
        exclude(group = "org.jetbrains.kotlin")
        exclude(group = "org.jetbrains", module = "annotations")
    }

    for (androidPlugin in listOf("com.android.application", "com.android.library")) {
        pluginManager.withPlugin(androidPlugin) {
            dependencies {
                add("testImplementation", catalog.junit)
                add("testImplementation", catalog.robolectric)
                add("testImplementation", catalog.json)
            }

            if (androidPlugin == "com.android.library") {
                val libraryDirectory = layout.projectDirectory.asFile
                val lists = libraryDirectory.listFiles().orEmpty().map { it.resolve("classes.list") }.filter { it.isFile }
                if (lists.isNotEmpty()) {
                    val unusedList = libraryDirectory.resolve("unused.list")
                    val compiledClasses = payloadClassesDirectory()
                    val checksUnlistedClasses = !extra.has("payloadClassesTask")
                    val projectPath = path
                    tasks.register("verifyPayloadClasses") {
                        description = "Fails when a payload class list names a missing class or a class sits in no list or in two"
                        dependsOn(payloadClassesTask())
                        inputs.dir(compiledClasses).withPathSensitivity(PathSensitivity.RELATIVE)
                        inputs.files(lists)
                        inputs.files(unusedList)
                        doLast {
                            val directory = compiledClasses.get().asFile
                            val compiled = directory.walkTopDown().filter { it.extension == "class" }
                                .map { it.relativeTo(directory).invariantSeparatorsPath.removeSuffix(".class") }.toSet()
                            val owners = mutableMapOf<String, MutableList<String>>()
                            lists.forEach { list ->
                                list.readLines().filter { it.isNotBlank() }.forEach { owners.getOrPut(it) { mutableListOf() }.add(list.parentFile.name) }
                            }
                            val missing = owners.keys.filter { it !in compiled }
                            val twice = owners.filterValues { it.size > 1 }
                            val unused = if (unusedList.isFile) unusedList.readLines().filter { it.isNotBlank() }.toSet() else emptySet()
                            val unlisted = if (checksUnlistedClasses) compiled - owners.keys - unused else emptySet()
                            val unusedAndListed = unused.intersect(owners.keys)
                            val missingUnused = unused - compiled
                            check(missing.isEmpty() && twice.isEmpty() && unlisted.isEmpty() && unusedAndListed.isEmpty() && missingUnused.isEmpty()) {
                                "Payload class lists of $projectPath disagree with the compiled classes: " +
                                    "listed but absent $missing, listed twice $twice, in no list $unlisted, " +
                                    "listed and unused $unusedAndListed, absent unused $missingUnused"
                            }
                        }
                    }
                }
            }

            val classList = layout.projectDirectory.file("classes.list").asFile
            if (androidPlugin == "com.android.application" && classList.isFile) {
                val library = checkNotNull(parent)
                val patterns = classList.readLines().filter { it.isNotBlank() }.map { "$it.class" }
                check(patterns.isNotEmpty()) { "No classes listed in $classList" }
                val classesDirectory = library.payloadClassesDirectory()
                val payloadClasses = tasks.register<Jar>("payloadClasses") {
                    archiveFileName.set("payload-classes.jar")
                    destinationDirectory.set(layout.buildDirectory.dir("payload"))
                    dependsOn("${library.path}:verifyPayloadClasses")
                    from(classesDirectory) {
                        include(patterns)
                    }
                }
                dependencies {
                    add("implementation", files(payloadClasses.flatMap { it.archiveFile }))
                    add("compileOnly", project(library.path))
                }
            }

            if (androidPlugin == "com.android.application") {
                extensions.configure<ApplicationExtension> {
                    testOptions.unitTests.isIncludeAndroidResources = true
                    sourceSets.getByName("main").manifest.srcFile(rootProject.file("config/extension/AndroidManifest.xml"))
                }
            } else {
                extensions.configure<LibraryExtension> {
                    testOptions.unitTests.isIncludeAndroidResources = true
                }
            }

            if (layout.projectDirectory.dir("src/main/js").asFile.isDirectory) {
                (extensions.getByName("androidComponents") as AndroidComponentsExtension<*, *, *>).onVariants { variant ->
                    val generate = tasks.register<GenerateWebAssets>("generate${variant.name.replaceFirstChar { it.uppercase() }}WebAssets") {
                        scripts.set(layout.projectDirectory.dir("src/main/js"))
                        packageName.set(
                            providers.provider {
                                extensionProject.extra.properties["webAssetsPackage"] as String?
                                    ?: "app.hxreborn.extension.${extensionProject.name.replace("-", "")}"
                            },
                        )
                        outputDirectory.set(layout.buildDirectory.dir("generated/webAssets/${variant.name}"))
                    }
                    variant.sources.java?.addGeneratedSourceDirectory(generate, GenerateWebAssets::outputDirectory)
                }
            }
        }
    }

    val checkstyleSources = extra.properties["extensionCheckstyleSources"] as? FileCollection ?: files("src/main/java")
    if (layout.projectDirectory.dir("src/main/java").asFile.isDirectory && !checkstyleSources.isEmpty) {
        apply(plugin = "checkstyle")
        dependencies {
            add("checkstyle", catalog.spring.javaformat.checkstyle)
        }
        val checkstyle = tasks.register<Checkstyle>("checkstyle") {
            source(checkstyleSources)
            classpath = files()
        }
        tasks.named { it == "check" }.configureEach {
            dependsOn(checkstyle)
        }
    }
}

val validationProjects = providers.gradleProperty("extensionShard").orNull?.let { shard ->
    val (index, count) = shard.split('/').map(String::toInt)
    require(index in 0 until count) { "Invalid extension shard $shard" }
    val families = extensionProjects.groupBy { it.path.substringAfter(":extensions:").substringBefore(':') }.toSortedMap()
    val loads = IntArray(count)
    families.values.map { projects ->
        val weight = projects.sumOf { module ->
            1 + module.fileTree("src/test").matching { include("**/*.java", "**/*.kt") }.files.size
        }
        projects to weight
    }.sortedByDescending { it.second }.flatMap { (projects, weight) ->
        val destination = loads.indices.minBy { loads[it] }
        loads[destination] += weight
        if (destination == index) projects else emptyList()
    }
} ?: extensionProjects

val extensionTestProjects = validationProjects.filter { module ->
    listOf("src/test/java", "src/test/kotlin").any { module.file(it).isDirectory }
}

tasks.register("testExtensions") {
    description = "Runs the unit tests of every extension module"
    dependsOn(
        extensionTestProjects.map { module ->
            module.tasks.named { it.startsWith("test") && it.endsWith("UnitTest") }
        },
    )
}

tasks.register("checkExtensions") {
    description = "Runs Checkstyle, lint and the MovieBox API level check of every extension module"
    dependsOn(
        validationProjects.map { module ->
            val lintsRelease = module.file("src/main/java").isDirectory
            module.tasks.named {
                it == "checkstyle" ||
                    it == "verifyPayloadClasses" ||
                    it == "checkMovieBoxApiLevel" ||
                    (it == "lintRelease" && lintsRelease)
            }
        },
    )
}
