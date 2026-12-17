/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.photoeditorpro.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.photoeditorproSettingsExtensionPatch
import app.morphe.patches.shared.misc.extension.sharedPatchesAboutExtensionPatch
import app.morphe.patches.shared.misc.patchesmenu.addAboutRow
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources
import org.w3c.dom.Element

private const val PATCHES_SETTINGS_STYLE_CLASS = "$EXTENSION_PACKAGE/settings/PatchesSettingsStyle;"
private val BRAND_ACCENT_VALUES = setOf("#ffff4950", "#ff4950")

internal val menuResourcesPatch = patch {
    dependsOn(photoeditorproSettingsExtensionPatch, sharedPatchesAboutExtensionPatch)

    execute {
        addAboutRow(AppCompatibilities.PHOTO_EDITOR_PRO)
        copyResources(
            "photoeditorpro",
            ResourceGroup(
                "drawable",
                "hx_photoeditorpro_ic_ad_off.xml",
                "hx_photoeditorpro_ic_back.xml",
                "hx_photoeditorpro_ic_bug.xml",
                "hx_photoeditorpro_ic_overlay.xml",
                "hx_photoeditorpro_ic_premium.xml",
                "hx_photoeditorpro_ic_progress.xml",
                "hx_photoeditorpro_ic_requests.xml",
                "hx_photoeditorpro_ic_share.xml",
                "hx_photoeditorpro_ic_timer.xml",
            ),
        )

        val accent = document("res/values/colors.xml").use { colors ->
            val elements = colors.getElementsByTagName("color")
            (0 until elements.length)
                .map { elements.item(it) as Element }
                .filter { it.textContent.trim().lowercase() in BRAND_ACCENT_VALUES }
                .map { it.getAttribute("name") }
                .sorted()
                .firstOrNull()
        } ?: throw PatchException("No host color with the brand accent value")

        mutableClassDefBy(PATCHES_SETTINGS_STYLE_CLASS)
            .replaceResourceIdStubs(ResourceType.COLOR, mapOf("accentColorId" to accent))
    }
}
