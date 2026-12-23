/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches

import app.morphe.patcher.patch.Patch
import app.morphe.patches.brainout.ads.removeAdsPatch
import app.morphe.patches.devcheck.misc.pairip.restoreVirtualizedMethodsPatch
import app.morphe.patches.moviebox.misc.settings.MOVIEBOX_MENU_PAYLOADS
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.vllo.misc.pairip.restoreStartupPatch
import java.io.File
import java.io.InputStream
import java.lang.reflect.Modifier
import java.security.MessageDigest
import java.util.function.Supplier

internal object BundlePatches {
    data class Declared(val source: String, val className: String, val field: String, val patch: Patch)

    val classesDirectory = File("build/classes/kotlin/main")

    private val payloadByDigest: Map<String, String> by lazy {
        ExtensionPayloads.resourceNames.associateBy { digest(ExtensionPayloads.bytes(it)) }
    }

    val declared: List<Declared> by lazy {
        classesDirectory.walkTopDown().filter { it.name.endsWith("Kt.class") }.flatMap { file ->
            val className = file.relativeTo(classesDirectory).invariantSeparatorsPath
                .removeSuffix(".class").replace('/', '.')
            val source = className.removePrefix("app.morphe.patches.").removeSuffix("Kt").replace('.', '/') + ".kt"
            Class.forName(className).declaredFields
                .filter { Modifier.isStatic(it.modifiers) && Patch::class.java.isAssignableFrom(it.type) }
                .mapNotNull { field ->
                    field.isAccessible = true
                    (field.get(null) as Patch?)?.let { Declared(source, className, field.name, it) }
                }
        }.toList()
    }

    private fun digest(bytes: ByteArray) =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private val extensionStreamProviders = Patch::class.java.getDeclaredField("extensionStreamProviders")
        .apply { isAccessible = true }

    private val patchesAssemblingTheirDexAtPatchTime = setOf<Patch>(
        removeAdsPatch,
        restoreVirtualizedMethodsPatch,
        restoreStartupPatch,
    )

    private val payloadsAssembledAtPatchTime = mapOf<Patch, Set<String>>(
        patchesSettingsPatch to MOVIEBOX_MENU_PAYLOADS.toSet(),
    )

    fun payloadsAssembledBy(patch: Patch): Set<String> = payloadsAssembledAtPatchTime[patch].orEmpty()

    fun addsDex(patch: Patch): Boolean = (extensionStreamProviders.get(patch) as List<*>).isNotEmpty()

    fun payloadsLoadedDirectlyBy(patch: Patch): Set<String> {
        if (patch in patchesAssemblingTheirDexAtPatchTime) return emptySet()
        @Suppress("UNCHECKED_CAST")
        val providers = extensionStreamProviders.get(patch) as List<Supplier<out Iterable<Supplier<InputStream>>>>
        return providers.flatMap { provider -> provider.get() }
            .map { stream ->
                val sha256 = digest(stream.get().use { it.readBytes() })
                checkNotNull(payloadByDigest[sha256]) {
                    "Unmapped extension stream in ${patch.name} (SHA-256 $sha256)"
                }
            }
            .toSet()
    }

    fun payloadsLoadedBy(patch: Patch, visited: MutableSet<Patch> = mutableSetOf()): Set<String> {
        if (!visited.add(patch)) return emptySet()
        val own = payloadsLoadedDirectlyBy(patch) + payloadsAssembledBy(patch)
        return own + patch.dependencies.flatMap { payloadsLoadedBy(it, visited) }
    }
}
