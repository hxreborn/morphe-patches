/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.ultimea.misc.equalizer

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import org.w3c.dom.Element
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.indexOfMasked
import app.morphe.patches.shared.misc.dart.dartAotLibrary
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.writeInt
import app.morphe.patches.shared.misc.dart.appendNativeCode
import app.morphe.patches.ultimea.misc.settings.nativeMethods
import app.morphe.patches.ultimea.misc.settings.replaceWithPlatformMethod
import app.morphe.patches.ultimea.misc.settings.patchesSettingsPatch

private const val INSTRUCTION_BYTES = 4
private const val STEP_LOAD_OFFSET = 16
private const val BRANCH_WITH_LINK = 0x94000000.toInt()
private const val BRANCH_IMMEDIATE_MASK = 0x03ffffff

private val SLIDER_RANGE_AND_STEP = "0010731e00f001fc0010631e007002fc00106c1e00f002fc".hexToByteArray()
private val SLIDER_RANGE_AND_STEP_MASK = ByteArray(SLIDER_RANGE_AND_STEP.size) { -1 }
private val LOAD_TENTH_DECIBEL = "4000005cc0035fd69a9999999999b93f".hexToByteArray()

@Suppress("unused")
val fineEqualizerPatch: Patch = patch(
    name = "Fine equalizer",
    description = "Adds 0.1 dB bands, band values and Undo to the equalizer screen. " +
        "On a mount install, presets are shared as text instead of a file.",
) {
    compatibleWith(AppCompatibilities.ULTIMEA)
    availability(requireArm64)
    dependsOn(patchesSettingsPatch, equalizerConnectionPatch)

    execute {
        for (name in listOf("movie", "music", "voice", "sport", "game", "night")) {
            val icon = EqualizerResources::class.java.getResourceAsStream("/ultimea/eq/$name.png")
                ?: throw PatchException("Missing equalizer icon: $name")
            resourceFile("assets/hx_ultimea/eq/$name.png").apply {
                parentFile.mkdirs()
                icon.use { writeBytes(it.readBytes()) }
            }
        }
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            val provider = document.createElement("provider")
            provider.setAttribute("android:name", "app.hxreborn.extension.ultimea.equalizer.presets.PresetShareProvider")
            provider.setAttribute("android:authorities", document.documentElement.getAttribute("package") + ".hx_equalizer_presets")
            provider.setAttribute("android:exported", "false")
            provider.setAttribute("android:grantUriPermissions", "true")
            application.appendChild(provider)
        }
        val library = dartAotLibrary()
        val bytes = library.readBytes()
        val range = bytes.indexOfMasked(SLIDER_RANGE_AND_STEP, SLIDER_RANGE_AND_STEP_MASK)
        if (range < 0 || bytes.indexOfMasked(SLIDER_RANGE_AND_STEP, SLIDER_RANGE_AND_STEP_MASK,
                range + INSTRUCTION_BYTES) >= 0) {
            throw PatchException("Expected one equalizer slider range and step")
        }
        val loader = bytes.appendNativeCode(LOAD_TENTH_DECIBEL)
        val step = range + STEP_LOAD_OFFSET
        bytes.writeInt(step, BRANCH_WITH_LINK or (((loader - step) shr 2) and BRANCH_IMMEDIATE_MASK))
        bytes.stopAutomaticPresetApply()
        val tile = nativeMethods.equalizerTileCallback()
        bytes.replaceWithPlatformMethod(tile, tile.loads("/device-eq").single(), nativeMethods)
        library.writeBytes(bytes)
    }
}

private object EqualizerResources
