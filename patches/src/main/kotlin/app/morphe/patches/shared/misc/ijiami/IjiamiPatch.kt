/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.ijiami

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.packageMetadata
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.morphe.patches.shared.misc.signature.stockSigningCertificate
import app.morphe.util.getNode
import app.morphe.util.inputStreamFromBundledResource
import org.w3c.dom.Element
import java.io.File
import java.util.logging.Logger

private const val NATIVE_LIBRARY = "libhxpatch.so"

private val PACKER_ABI_BY_LIBRARY_ABI = mapOf(
    "arm64-v8a" to "arm64-v8a",
    "armeabi-v7a" to "armeabi",
)

private const val CERTIFICATE_ASSET = "assets/hx.cer"
private const val FACTORY_ASSET = "assets/hx.factory"
private const val APP_HOOK_ASSET = "assets/hx.hook"

private const val DELEGATE_FACTORY = "hx.Delegate"
private const val FACTORY_ATTRIBUTE = "android:appComponentFactory"

private const val SIGNATURE_CHECK_CLASS = "Lcom/ijiami/residconfusion/ConfusionUtils;"

private val logger = Logger.getLogger("app.morphe.patches.shared.misc.ijiami")

internal fun bundledIjiamiResource(name: String): ByteArray {
    val resource = inputStreamFromBundledResource("ijiami", name)
        ?: throw PatchException("Missing bundled resource: ijiami/$name")

    return resource.use { it.readBytes() }
}

internal fun editIjiamiPayload(block: IjiamiPayload.() -> Unit) {
    val classes = resourceFile("classes.dex")
    val container = IjiamiContainer.of(classes.readBytes())

    val payload = container.decrypt()
    val editable = IjiamiPayload(PayloadDex.split(payload), container.opaqueRanges)
    editable.block()
    editable.seal()

    classes.writeBytes(container.rebuild(payload))
    appendCodeOverlay(editable.editedPackerStubs)
}

internal val ijiamiPatch = patch {
    execute {
        val profiles = nativeProfiles()
        if (profiles.isEmpty()) {
            throw PatchException(
                "No supported Ijiami packer library in assets of ${packageMetadata.packageName} " +
                    "${packageMetadata.versionName}. Patch a version listed as supported for this app.",
            )
        }
        profiles.forEach { (abi, profile) -> installNativeLibrary(abi, profile) }

        val dexEntry = freeDexEntry()
        resourceFile(dexEntry, copy = false).writeBytes(bundledIjiamiResource("boot.dex"))
        resourceFile(CERTIFICATE_ASSET, copy = false)
            .writeBytes(packageMetadata.stockSigningCertificate().encoded)

        val packerFactory = interposeComponentFactory()
        resourceFile(FACTORY_ASSET, copy = false).writeText(packerFactory)
        logger.info("Component factory: $packerFactory -> $DELEGATE_FACTORY ($dexEntry)")

        editIjiamiPayload {
            val check = methodOrNull(SIGNATURE_CHECK_CLASS, "check")
            if (check == null) {
                logger.fine("No editable $SIGNATURE_CHECK_CLASS->check in payload")
            } else {
                check.returnEarly()
                logger.info("Disabled $SIGNATURE_CHECK_CLASS->check")
            }
        }
    }
}

private fun packerLibraries(packerAbi: String): List<File> =
    resourceFile("assets").listFiles().orEmpty().sorted().flatMap { directory ->
        File(directory, packerAbi).listFiles { file -> file.name.endsWith(".so") }.orEmpty().sorted()
    }

private fun nativeProfiles(): Map<String, NativeProfile> =
    PACKER_ABI_BY_LIBRARY_ABI.mapNotNull { (abi, packerAbi) ->
        val libraries = packerLibraries(packerAbi)
        if (libraries.isEmpty() || !shipsNativeLibraries(abi)) return@mapNotNull null

        val profile = libraries.firstNotNullOfOrNull { NativeProfiles.forLibexecOrNull(it.readBytes()) }
        if (profile == null) {
            val packer = libraries.maxBy { it.length() }
            logger.warning(
                "Unsupported Ijiami native packer build for $abi: " +
                    "${packer.parentFile.parentFile.name}/$packerAbi/${packer.name} sha-256 " +
                    NativeProfiles.sha256(packer.readBytes()),
            )
        }
        profile?.let { abi to it }
    }.toMap()

private fun installNativeLibrary(abi: String, profile: NativeProfile) {
    resourceFile("lib/$abi/$NATIVE_LIBRARY", copy = false).writeBytes(bundledIjiamiResource(profile.resource))
    logger.info("Native packer profile for $abi: ${profile.name}")
}

private fun shipsNativeLibraries(abi: String) =
    resourceFile("lib/$abi").isDirectory || !resourceFile("lib").isDirectory

private fun interposeComponentFactory(): String =
    document("AndroidManifest.xml").use { manifest ->
        val application = manifest.getNode("application") as? Element
            ?: throw PatchException("AndroidManifest.xml declares no application")

        val declared = application.getAttribute(FACTORY_ATTRIBUTE)
        if (declared.isEmpty()) {
            throw PatchException(
                "Missing $FACTORY_ATTRIBUTE in AndroidManifest.xml",
            )
        }
        if (declared == DELEGATE_FACTORY) {
            throw PatchException("Ijiami support is already applied")
        }

        val packageName = application.ownerDocument.documentElement.getAttribute("package")
            .ifEmpty { packageMetadata.packageName }
        application.setAttribute(FACTORY_ATTRIBUTE, DELEGATE_FACTORY)
        resolveComponentName(declared, packageName)
    }

private fun resolveComponentName(name: String, packageName: String) = when {
    name.startsWith(".") -> packageName + name
    '.' in name -> name
    else -> "$packageName.$name"
}

private fun freeDexEntry() =
    generateSequence(2) { it + 1 }
        .map { "classes$it.dex" }
        .first { !resourceFile(it).exists() }

internal fun installAppHook(hookDex: ByteArray, hookClass: String) {
    installIjiamiExtension(hookDex)
    resourceFile(APP_HOOK_ASSET, copy = false).writeText(hookClass)
}

internal fun installIjiamiExtension(dex: ByteArray) {
    resourceFile(freeDexEntry(), copy = false).writeBytes(dex)
}
