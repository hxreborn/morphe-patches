/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.theme

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonAccentColorPickerExtensionPatch
import app.morphe.patches.shared.misc.proton.ACCENT_COLOR_CLASS
import app.morphe.patches.shared.misc.proton.CORE_BRAND_COLORS
import app.morphe.patches.shared.misc.proton.accentOverlayPatch
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.transformBrandColors

private object PassPalette {
    const val BLUE_IRIS = 0xFF9292F9L
    const val CORNFLOWER = 0xFF7777F8L
    const val SLATE_BLUE = 0xFF6464CEL
    const val EBONY_CLAY = 0xFF282848L
    const val YANKEES_BLUE = 0xFF202038L
    const val ELECTRIC_INDIGO = 0xFF6243E6L
    const val LAVENDER_BLOOM = 0xFFA792FFL
    const val LAVENDER_MIST = 0xFFE6E0FEL
    const val BABY_BLUE_EYES = 0xFFF2EFFFL
}

private val PASS_BRAND_COLORS = listOf(
    PassPalette.BLUE_IRIS,
    PassPalette.CORNFLOWER,
    PassPalette.SLATE_BLUE,
    PassPalette.EBONY_CLAY,
    PassPalette.YANKEES_BLUE,
    PassPalette.ELECTRIC_INDIGO,
    PassPalette.LAVENDER_BLOOM,
    PassPalette.LAVENDER_MIST,
    PassPalette.BABY_BLUE_EYES,
)

private const val ORCHID_HUE = 0xFFA779FFL
private const val AMETHYST_HAZE = 0xFFB994FFL
private const val LAVENDER_HAZE = 0xFF8B66D4L
private const val MYSTIC_NIGHT = 0xFF30284AL
private const val DEEP_BIRCH = 0xFF242138L
private const val ORCHID_PINK = 0xFFBA80E6L
private const val ROYAL_PURPLE = 0xFF7328C5L
private const val LAVENDER_FLORAL = 0xFFBA80E6L
private const val LAVENDER_PINK = 0xFFECDFFAL
private const val LILAC_MIST = 0xFFF6F0FDL

private const val LOGIN_INTERACTION_NORM_MAJOR_1 = 6
private const val LOGIN_INTERACTION_NORM_MAJOR_2 = 7
private const val LOGIN_INTERACTION_NORM = 8
private const val LOGIN_INTERACTION_NORM_MINOR_1 = 9
private const val LOGIN_INTERACTION_NORM_MINOR_2 = 10

private val DARK_LOGIN_INTERACTION_ROLES = mapOf(
    LOGIN_INTERACTION_NORM_MAJOR_1 to ORCHID_HUE,
    LOGIN_INTERACTION_NORM_MAJOR_2 to AMETHYST_HAZE,
    LOGIN_INTERACTION_NORM to LAVENDER_HAZE,
    LOGIN_INTERACTION_NORM_MINOR_1 to MYSTIC_NIGHT,
    LOGIN_INTERACTION_NORM_MINOR_2 to DEEP_BIRCH,
)

private val LIGHT_LOGIN_INTERACTION_ROLES = mapOf(
    LOGIN_INTERACTION_NORM_MAJOR_1 to ORCHID_PINK,
    LOGIN_INTERACTION_NORM_MAJOR_2 to ROYAL_PURPLE,
    LOGIN_INTERACTION_NORM to LAVENDER_FLORAL,
    LOGIN_INTERACTION_NORM_MINOR_1 to LAVENDER_PINK,
    LOGIN_INTERACTION_NORM_MINOR_2 to LILAC_MIST,
)

private const val TRANSFORM_PACKED_BRAND_COLOR = "$ACCENT_COLOR_CLASS->transformPackedBrandColor(J)J"

@Suppress("unused")
val accentColorPatch: Patch = patch(
    name = "Custom accent color",
    description = "Changes the accent color. Choose a color in the patches menu.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(protonAccentColorPickerExtensionPatch)
    dependsOn(patchesSettingsPatch, accentOverlayPatch)

    execute {
        markPatchMetadata("accentColor", accentColorPatch)
        transformBrandColors(CORE_BRAND_COLORS + PASS_BRAND_COLORS)

        PassColorsInitializerFingerprint.matchOrNull()?.method?.apply {
            transformPassColors(DARK_LOGIN_INTERACTION_ROLES, TRANSFORM_PACKED_BRAND_COLOR)
            transformPassColors(LIGHT_LOGIN_INTERACTION_ROLES, TRANSFORM_PACKED_BRAND_COLOR)
        }
    }
}
