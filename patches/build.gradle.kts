import com.android.tools.r8.CompilationMode
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.OutputMode
import com.android.tools.r8.utils.ArchiveResourceProvider
import org.gradle.kotlin.dsl.support.serviceOf
import ru.vyarus.gradle.plugin.animalsniffer.AnimalSniffer
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    alias(libs.plugins.animalsniffer)
}

group = "app.hxreborn"

patches {
    about {
        name = "hxreborn’s patches"
        description = "Unlocks premium features and removes ads and tracking in 200+ Android apps"
        source = "git@github.com:hxreborn/morphe-patches.git"
        author = "hxreborn"
        contact = "https://github.com/hxreborn/morphe-patches/issues"
        website = "https://github.com/hxreborn/morphe-patches"
        license = "GPLv3"
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
}

sourceSets {
    create("tools") {
        java.srcDir("src/tools/java")
        compileClasspath += sourceSets["main"].compileClasspath
        runtimeClasspath += sourceSets["main"].runtimeClasspath
    }
}

val patcher = "app.morphe:morphe-patcher:${libs.versions.morphe.patcher.get()}"

val bundleSignerClasspath = configurations.detachedConfiguration(dependencies.create(patcher))

dependencies {
    implementation(libs.morphe.patches.library)
    implementation(libs.pngj)
    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.core)
    testImplementation(libs.asm)
    testImplementation(libs.arsclib)
    testImplementation(patcher)
    add("toolsImplementation", patcher)

    signature(libs.android.api.signature) { artifact { type = "signature" } }
}

animalsniffer {
    sourceSets = emptyList()
}

val addResourcesJson = tasks.register<JavaExec>("addResourcesJson") {
    description = "Converts the translated addresources strings to JSON"

    val source = layout.projectDirectory.dir("src/main/resources/addresources")
    val output = layout.buildDirectory.dir("generated/addresources-json")
    inputs.dir(source)
    outputs.dir(output)

    classpath = files(sourceSets["main"].output.classesDirs, configurations.runtimeClasspath)
    mainClass.set("app.morphe.patches.all.misc.resources.TranslationsJson")
    args(source.asFile.path, output.get().asFile.path)
}

sourceSets.main {
    resources.srcDir(addResourcesJson)
}

tasks {
    processResources {
        from(rootProject.files("LICENSE", "NOTICE", "third-party/licenses/Apache-2.0.txt")) { into("hxreborn/license") }
    }

    jar {
        exclude("ar/com/hjg/pngj/pixels/ImageLine*.class")
        exclude(
            "com/google/gson/**",
            "META-INF/maven/com.google.code.gson/**",
            "META-INF/proguard/gson.pro",
            "app/morphe/util/PatchListGeneratorKt*.class",
            "app/morphe/util/JsonPatch*.class",
            "app/morphe/util/JsonCompatibility*.class",
        )
        exclude("LICENSE.txt", "NOTICE.txt")
        from(rootProject.file("LICENSE"))
        from(rootProject.file("NOTICE"))
        from(rootProject.file("third-party/licenses")) { into("META-INF/third-party/licenses") }

        doLast {
            val archive = archiveFile.get().asFile
            val stripped = File(archive.parentFile, archive.name + ".tmp")
            ZipFile(archive).use { zip ->
                ZipOutputStream(stripped.outputStream()).use { out ->
                    zip.entries().asSequence().filterNot { it.isDirectory }.forEach { entry ->
                        out.putNextEntry(ZipEntry(entry))
                        zip.getInputStream(entry).use { it.copyTo(out) }
                        out.closeEntry()
                    }
                }
            }
            stripped.renameTo(archive)
        }
    }

    processResources {
        exclude("addresources/values-*/*/strings.xml")
        val bundleVersion = project.version.toString()
        inputs.property("version", bundleVersion)
        filesMatching("bundle-version.txt") {
            expand("version" to bundleVersion)
        }
    }

    withType<Test> {
        useJUnitPlatform()
    }

    val strippedPayloadsDirectory = layout.buildDirectory.dir("strippedPayloads")
    val unstrippedResourcesDirectory = processResources.map { it.destinationDir }
    val stripPayloadClasses = register<JavaExec>("stripPayloadClasses") {
        description = "Removes the empty resource holder class and the classes a removed.list names from the payload dexes"
        classpath = sourceSets["tools"].runtimeClasspath
        mainClass.set("app.hxreborn.payloadtools.StripPayloadClasses")
        inputs.files(unstrippedResourcesDirectory.map { directory -> fileTree(directory) { include("**/*.mpe") } })
            .withPropertyName("payloads")
        val extensionsDirectory = rootProject.file("extensions")
        inputs.files(fileTree(extensionsDirectory) {
            include("*/*/removed.list")
        }).withPropertyName("removedLists")
        outputs.dir(strippedPayloadsDirectory).withPropertyName("strippedPayloads")
        argumentProviders.add {
            listOf(
                unstrippedResourcesDirectory.get().absolutePath,
                extensionsDirectory.absolutePath,
                strippedPayloadsDirectory.get().asFile.absolutePath,
            )
        }
        val fileSystem = serviceOf<FileSystemOperations>()
        doFirst {
            fileSystem.delete { delete(strippedPayloadsDirectory) }
        }
    }

    val patchCatalogDirectory = layout.buildDirectory.dir("patchCatalog")
    val generatePatchCatalog = register<JavaExec>("generatePatchCatalog") {
        description = "Writes every named patch with its compatible package names to patch-catalog.tsv, and the packages behind the Patches menu scope, each app family and each alias scope to changelog-scopes.tsv"
        classpath = sourceSets["tools"].runtimeClasspath
        mainClass.set("app.hxreborn.patchcatalog.PatchCatalogWriter")
        val patchClasses = sourceSets["main"].output.classesDirs
        inputs.files(patchClasses).withPropertyName("patchClasses")
        outputs.dir(patchCatalogDirectory).withPropertyName("patchCatalog")
        argumentProviders.add {
            listOf(patchCatalogDirectory.get().file("patch-catalog.tsv").asFile.absolutePath) +
                patchClasses.files.map { it.absolutePath }
        }
        val fileSystem = serviceOf<FileSystemOperations>()
        doFirst {
            fileSystem.delete { delete(patchCatalogDirectory) }
        }
    }

    jar {
        notCompatibleWithConfigurationCache("morphe-patches-gradle-plugin adds a doLast action that captures the Project")
        from(generatePatchCatalog)
        from(stripPayloadClasses)
        eachFile {
            if (name.endsWith(".mpe") && !file.startsWith(strippedPayloadsDirectory.get().asFile)) exclude()
        }
    }

    test {
        dependsOn(stripPayloadClasses, generatePatchCatalog)
        classpath = files(strippedPayloadsDirectory, patchCatalogDirectory) + classpath
    }

    register<Sync>("prepareBundleSigner") {
        from(bundleSignerClasspath)
        into(layout.buildDirectory.dir("bundleSigner"))
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn("buildAndroid")

        classpath = sourceSets["main"].runtimeClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
    }

    val desugarPatchesClasses = register("desugarPatchesClasses") {
        description = "Desugars the patches file classes to API level 26 for the Android API check"
        val patchesFile = jar.flatMap { it.archiveFile }
        val classpath = sourceSets["main"].compileClasspath
        val output = layout.buildDirectory.file("animalsniffer/patches-desugared.jar")

        inputs.file(patchesFile)
        inputs.files(classpath)
        outputs.file(output)

        doLast {
            val patchesPath = patchesFile.get().asFile.toPath()
            val outputPath = output.get().asFile.toPath()

            D8.run(
                D8Command.builder()
                    .addProgramResourceProvider(ArchiveResourceProvider.fromArchive(patchesPath, true))
                    .addClasspathFiles(classpath.files.filter { it.exists() }.map { it.toPath() })
                    .setMode(CompilationMode.DEBUG)
                    .setMinApiLevel(26)
                    .setOutput(outputPath, OutputMode.ClassFile)
                    .build()
            )
        }
    }

    val extractPatchesClasses = register<Sync>("extractPatchesClasses") {
        description = "Extracts the desugared patches classes for the Android API check"
        from(desugarPatchesClasses.map { zipTree(it.outputs.files.singleFile) }) {
            include("**/*.class")
        }
        into(layout.buildDirectory.dir("animalsniffer/patches-classes"))
    }

    val checkAndroidApi = register<AnimalSniffer>("checkAndroidApi") {
        description = "Checks that the patches file only uses APIs available on Android."
        group = "verification"

        source(files(extractPatchesClasses))
        classpath = sourceSets["main"].compileClasspath
        animalsnifferSignatures = configurations["signature"]
        animalsnifferClasspath = configurations["animalsniffer"]
        sourcesDirs = sourceSets["main"].allSource.sourceDirectories
        reports.text.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.text")
        reports.csv.outputLocation = layout.buildDirectory.file("reports/animalsniffer/patches.csv")
    }

    check {
        dependsOn(checkAndroidApi)
    }

    named("buildAndroid") {
        dependsOn(checkAndroidApi)
        notCompatibleWithConfigurationCache("The Morphe patches plugin reads the project while the task runs")
    }

    publish {
        dependsOn("generatePatchesList")
    }
}
