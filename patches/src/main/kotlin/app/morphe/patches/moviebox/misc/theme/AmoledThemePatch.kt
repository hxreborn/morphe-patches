/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.moviebox.misc.theme

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.Document
import app.morphe.patches.moviebox.misc.playback.playbackPatch
import app.morphe.patches.moviebox.misc.settings.markPatchApplied
import app.morphe.patches.moviebox.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64StandardInstall
import app.morphe.util.asSequence
import app.morphe.util.childElementsSequence
import app.morphe.util.findElementByAttributeValueOrThrow
import org.w3c.dom.Element

private const val PAGE_RGB = "101114"
private const val BLACK_RGB = "000000"
private const val CARD_COLOR = "white_6"
private const val CARD_OVERLAY = "#14ffffff"
private const val PAGE_BACKGROUND = "@color/bg_01"
private const val SHEET_BACKGROUND = "@color/gray_dark_10"
private const val HEADER_STYLE = "Widget.MaterialComponents.AppBarLayout.Surface"
private const val SHEET_CONTENT_ID = "@id/cl_content"

private val PAGE_FADES = mapOf(
    "bg_home_sub_banner_background" to listOf("android:endColor"),
    "bg_home_sub_banner_bottom_mask" to listOf("android:endColor"),
    "gradient_gray_light" to listOf("android:centerColor", "android:endColor"),
)

private fun Document.blackenPageColors() {
    documentElement.childElementsSequence()
        .filter { it.textContent.endsWith(PAGE_RGB) }
        .ifEmpty { throw PatchException("No color ends with $PAGE_RGB") }
        .forEach { it.textContent = it.textContent.removeSuffix(PAGE_RGB) + BLACK_RGB }
}

@Suppress("unused")
val amoledThemePatch: Patch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black.",
) {
    compatibleWith(AppCompatibilities.MOVIEBOX)
    dependsOn(playbackPatch, patchesSettingsPatch)
    availability(requireArm64StandardInstall)

    execute {
        markPatchApplied(amoledThemePatch)

        document("res/values-night/colors.xml").use { it.blackenPageColors() }

        document("res/values/colors.xml").use { document ->
            document.blackenPageColors()
            document.getElementsByTagName("color")
                .findElementByAttributeValueOrThrow("name", CARD_COLOR)
                .textContent = CARD_OVERLAY
        }

        document("res/values/styles.xml").use { document ->
            document.getElementsByTagName("style")
                .findElementByAttributeValueOrThrow("name", HEADER_STYLE)
                .getElementsByTagName("item")
                .findElementByAttributeValueOrThrow("name", "android:background")
                .textContent = PAGE_BACKGROUND
        }

        document("res/layout/dialog_download_res_main.xml").use {
            it.documentElement.setAttribute("android:background", SHEET_BACKGROUND)
        }

        document("res/layout/fragment_download_res_group_main.xml").use { document ->
            val views = document.getElementsByTagName("*")
            views.findElementByAttributeValueOrThrow("android:id", SHEET_CONTENT_ID)
                .setAttribute("android:backgroundTint", SHEET_BACKGROUND)
            views.asSequence()
                .filterIsInstance<Element>()
                .filter { it.getAttribute("android:background") == PAGE_BACKGROUND }
                .forEach { it.setAttribute("android:background", SHEET_BACKGROUND) }
        }

        PAGE_FADES.forEach { (name, attributes) ->
            document("res/drawable/$name.xml").use { document ->
                val gradient = document.documentElement.childElementsSequence().single { it.tagName == "gradient" }
                attributes.forEach { gradient.setAttribute(it, PAGE_BACKGROUND) }
            }
        }

        document("res/layout/fragment_home_shorts_staggered.xml").use {
            it.documentElement.setAttribute("android:background", PAGE_BACKGROUND)
        }
    }
}
