/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.theme

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonpass.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.proton.AMOLED_THEME_CLASS
import app.morphe.patches.shared.misc.proton.amoledBackgroundOverlayPatch
import app.morphe.patches.shared.misc.proton.markFeaturePatched
import app.morphe.patches.shared.misc.proton.markPatchMetadata
import app.morphe.patches.shared.misc.proton.transformCoreDarkBackgrounds
import app.morphe.util.findElementByAttributeValueOrThrow

private const val INPUT_BACKGROUND_NORM = 36
private const val INPUT_BACKGROUND_STRONG = 37
private const val BACKGROUND_NORM = 41
private const val BACKGROUND_WEAK = 42
private const val BACKGROUND_MEDIUM = 43
private const val BACKGROUND_STRONG = 44
private const val BOTTOM_BAR_BACKGROUND = 63
private const val BOTTOM_SHEET_BACKGROUND = 64
private const val ITEM_DETAIL_BACKGROUND = 65
private const val EERIE_BLACK = 0xFF191927L
private val DARK_BACKGROUND_ROLES = listOf(BACKGROUND_NORM, BACKGROUND_STRONG, ITEM_DETAIL_BACKGROUND)
    .associateWith { EERIE_BLACK }
private const val DARK_GUNMETAL = 0xFF1F1F31L
private const val STORMY_NIGHT = 0xFF222230L
private const val MYSTIC_NIGHT_FALL = 0xFF282839L
private const val VALLEY_NIGHT = 0xFF302D45L
private const val SHADOWY_COVE = 0xFF13131DL
internal val DARK_RAISED_SURFACE_ROLES = mapOf(
    INPUT_BACKGROUND_NORM to STORMY_NIGHT,
    INPUT_BACKGROUND_STRONG to MYSTIC_NIGHT_FALL,
    BACKGROUND_WEAK to DARK_GUNMETAL,
    BACKGROUND_MEDIUM to VALLEY_NIGHT,
    BOTTOM_BAR_BACKGROUND to SHADOWY_COVE,
    BOTTOM_SHEET_BACKGROUND to DARK_GUNMETAL,
)
private const val NIGHT_STYLES = "res/values-night/styles.xml"
private const val SPLASH_STYLE = "ProtonTheme.Splash.Pass"
private const val SPLASH_BACKGROUND_ITEM = "windowSplashScreenBackground"
private const val BLACK_RESOURCE = "@android:color/black"

private val amoledSplashBackgroundPatch = patch {
    execute {
        document(NIGHT_STYLES).use { document ->
            document.getElementsByTagName("style")
                .findElementByAttributeValueOrThrow("name", SPLASH_STYLE)
                .getElementsByTagName("item")
                .findElementByAttributeValueOrThrow("name", SPLASH_BACKGROUND_ITEM)
                .textContent = BLACK_RESOURCE
        }
    }
}

@Suppress("unused")
val amoledThemePatch: Patch = patch(
    name = "AMOLED dark theme",
    description = "Replaces the dark theme background with pure black and can dim bars, cards, banners and sheets.",
) {
    compatibleWith(AppCompatibilities.PROTON_PASS, AppCompatibilities.PROTON_PASS_FDROID)
    dependsOn(patchesSettingsPatch, amoledSplashBackgroundPatch, amoledBackgroundOverlayPatch)

    execute {
        markPatchMetadata("amoledDarkTheme", amoledThemePatch, withDescription = true)
        markFeaturePatched(AMOLED_THEME_CLASS)
        transformCoreDarkBackgrounds()

        PassColorsInitializerFingerprint.method.transformPassColors(
            DARK_BACKGROUND_ROLES,
            "$AMOLED_THEME_CLASS->transformPackedBackground(J)J",
        )
        PassColorsInitializerFingerprint.method.transformPassColors(
            DARK_RAISED_SURFACE_ROLES,
            "$AMOLED_THEME_CLASS->transformPackedRaisedSurface(J)J",
        )
    }
}
