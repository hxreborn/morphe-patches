/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.tradingview.chart.tutorial

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

@Suppress("unused")
val skipChartTourPatch: Patch = patch(
    name = "Skip chart tour",
    description = "Skips the toolbar tour that covers the chart on first use and after app updates.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("skipChartTour", skipChartTourPatch)
        NewUserTutorialFingerprint.method.returnEarly(false)
        UpdatedUserTutorialFingerprint.method.returnEarly(false)
    }
}
