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
import app.morphe.patches.snapseed.misc.settings.MISSING_FEATURES
import app.morphe.patches.snapseed.misc.settings.markPatchApplied
import app.morphe.patches.snapseed.misc.settings.patchesSettingsPatch
import app.morphe.patches.snapseed.shared.forceServerFlags

@Suppress("unused")
val restoreMissingFeaturesPatch: Patch = patch(
    name = "Restore missing features",
    description = "Brings back features that patched apps lose, such as Layouts, Denoise, camera RAW, tool sorting, " +
        "screen density and the language picker.",
) {
    compatibleWith(AppCompatibilities.SNAPSEED)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("missingFeatures", restoreMissingFeaturesPatch)
        forceServerFlags(
            listOf(MISSING_FEATURES),
            enabled = true,
            "isCameraExposureControlEnabled",
            "isCameraRawEnabled",
            "isCameraRawFaithfulPreviewTonemapEnabled",
            "isCollageEnabled",
            "isDenoiseEnabled",
            "isDoubleExposureGalleryPickerEnabled",
            "isGalleryPagedLoadingEnabled",
            "isLanguagePickerEnabled",
            "isScreenDensityChoiceEnabled",
            "isSuggestedFavoriteToolsEnabled",
            "isToolboxSortOptionsEnabled",
            "isUiPerformanceOptimizationsEnabled",
            "isZeroProcessingEnabled",
        )
    }
}
