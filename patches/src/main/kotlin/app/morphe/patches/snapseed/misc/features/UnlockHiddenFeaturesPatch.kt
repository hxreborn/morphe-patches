/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.snapseed.misc.features

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.snapseed.misc.settings.AUTO_BUTTON
import app.morphe.patches.snapseed.misc.settings.HIDDEN_FEATURES
import app.morphe.patches.snapseed.misc.settings.RECENT_PHOTOS
import app.morphe.patches.snapseed.misc.settings.markPatchApplied
import app.morphe.patches.snapseed.misc.settings.patchesSettingsPatch
import app.morphe.patches.snapseed.shared.forceServerFlags

@Suppress("unused")
val unlockHiddenFeaturesPatch: Patch = patch(
    name = "Unlock hidden features",
    description = "Adds a one-tap Auto button, more Layouts tools, camera focus peaking and denoise, recent photos, " +
        "star ratings, frames outside the photo, color palettes, export settings, last edits for several photos " +
        "and full HEIC photo data.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("hiddenFeatures", unlockHiddenFeaturesPatch)
        forceServerFlags(
            listOf(HIDDEN_FEATURES),
            enabled = true,
            "getEnableOneUpReviewMode",
            "getEnableScrollableOneUp",
            "isAlternativeUiThemesEnabled",
            "isApplyLastEditsEnabled",
            "isCameraDenoiseEnabled",
            "isCameraFocusPeakingEnabled",
            "isCameraQuickSettingsTileEnabled",
            "isCollageAdditionalMaskShapes",
            "isCollageAutoSaveToggleEnabled",
            "isCollageBackgroundGrainEnabled",
            "isCollageClipToLayerBelowEnabled",
            "isCollageExtraFontsEnabled",
            "isCollageFreehandEnabled",
            "isCollageMyTemplatesMenuEnabled",
            "isCollageShapeStickersEnabled",
            "isConfigurableSaveSettingsEnabled",
            "isFramesOutsideOptionsEnabled",
            "isHeifFullExifEnabled",
            "isRichTextEnabled",
        )
        forceServerFlags(
            listOf(HIDDEN_FEATURES, AUTO_BUTTON),
            enabled = true,
            "isAutoCorrectFavoritesToggleEnabled",
        )
        forceServerFlags(listOf(HIDDEN_FEATURES, RECENT_PHOTOS), enabled = true, "isRecentPhotosEnabled")
    }
}
