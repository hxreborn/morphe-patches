/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.accent

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.extendWithLicensed
import app.morphe.patches.shared.misc.extension.sharedActivityCallbacksAdapterExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedColorResourceTableExtensionPatch
import app.morphe.patches.shared.misc.pepper.privacy.PepperApplicationOnCreateFingerprint
import app.morphe.patches.shared.misc.pepper.settings.markPatchApplied
import app.morphe.patches.shared.misc.pepper.settings.patchesSettingsPatch
import app.morphe.patches.shared.misc.smali.replaceStub
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

private const val MATERIAL_YOU_ACCENT = "Lapp/hxreborn/extension/pepper/accent/MaterialYouAccent;"

private val brandSurfaces = mapOf(
    "bg_accent_brand_muted" to listOf(50 to 900, 100 to 800, 200 to 700),
    "bg_accent_brand_primary" to listOf(600 to 700, 700 to 600, 800 to 500),
    "bg_accent_brand_secondary" to listOf(700 to 800, 800 to 700, 900 to 600),
    "bg_accent_brand_tertiary" to listOf(800 to 900, 900 to 800, 1000 to 700),
    "bg_accent_brand_quaternary" to listOf(900 to 1000, 1000 to 900, 1000 to 800),
)
private val foregroundRoles = listOf(600 to 200, 700 to 300, 800 to 400)
private val interactions = listOf("", "_hover", "_pressed")
private val colorRoles = brandSurfaces +
    mapOf(
        "bg_accent_link" to brandSurfaces.getValue("bg_accent_brand_primary"),
        "bg_accent_link_muted" to brandSurfaces.getValue("bg_accent_brand_muted"),
    ) + listOf("border", "graphic", "text").flatMap { role ->
        listOf("brand", "price", "link").map { accent -> "${role}_accent_$accent" to foregroundRoles }
    }

private val pepperAccentExtensionPatch = patch {
    dependsOn(sharedColorResourceTableExtensionPatch, sharedActivityCallbacksAdapterExtensionPatch)
    extendWithLicensed("extensions/hxreborn/pepper-accent.mpe")
}

@Suppress("unused")
val materialYouAccentPatch: Patch = patch(
    name = "Material You accent",
    description = "Adds an accent colour setting to use your system palette on Android 12 and later.",
) {
    compatibleWith(*AppCompatibilities.PEPPER_APPS)
    dependsOn(patchesSettingsPatch, pepperAccentExtensionPatch)

    execute {
        resolvePalette()
        PepperApplicationOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { p0 }, $MATERIAL_YOU_ACCENT->initialize(Landroid/app/Application;)V",
        )
        markPatchApplied("materialYouAccent", materialYouAccentPatch)
        copyResources("pepper", ResourceGroup("drawable", "hx_pepper_ic_accent.xml"))
    }
}

private fun resolvePalette() {
    val entries = listOf("", "static_").flatMap { prefix ->
        colorRoles.flatMap { (role, tones) ->
            interactions.zip(tones).flatMap { (state, tone) ->
                listOf(resourceId(ResourceType.COLOR, "$prefix$role$state").toInt(), tone.first, tone.second)
            }
        }
    }
    mutableClassDefBy(MATERIAL_YOU_ACCENT).replaceStub(
        "paletteEntries",
        1,
        """
            const v0, ${entries.size}
            new-array v0, v0, [I
            fill-array-data v0, :palette
            return-object v0
            :palette
            .array-data 4
                ${entries.joinToString("\n")}
            .end array-data
        """,
    )
}
