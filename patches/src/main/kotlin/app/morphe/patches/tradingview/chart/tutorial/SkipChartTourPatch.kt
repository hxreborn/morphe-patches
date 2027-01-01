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
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tradingview.misc.settings.addInstructionsWhenSwitchOn
import app.morphe.patches.tradingview.misc.settings.markPatchApplied
import app.morphe.patches.tradingview.misc.settings.patchesSettingsPatch

private const val SKIP_CHART_TOUR_KEY = "skip_chart_tour"

@Suppress("unused")
val skipChartTourPatch: Patch = patch(
    name = "Skip chart tour",
    description = "Skips the toolbar tour that covers the chart on first use and after app updates.",
) {
    compatibleWith(AppCompatibilities.TRADINGVIEW)
    dependsOn(patchesSettingsPatch)

    execute {
        markPatchApplied("skipChartTour", skipChartTourPatch)
        val tourOffer = ChartTourOfferFingerprint.methodOrNull
        if (tourOffer != null) {
            tourOffer.offerNothingWhenTourSkipped()
        } else {
            NewUserTutorialFingerprint.method.returnFalseWhenTourSkipped()
            UpdatedUserTutorialFingerprint.method.returnFalseWhenTourSkipped()
        }
    }
}

private fun MutableMethod.offerNothingWhenTourSkipped() = addInstructionsWhenSwitchOn(
    SKIP_CHART_TOUR_KEY,
    """
        invoke-static { }, Ljava/util/Collections;->emptyList()Ljava/util/List;
        move-result-object t0
        return-object t0
    """,
)

private fun MutableMethod.returnFalseWhenTourSkipped() = addInstructionsWhenSwitchOn(
    SKIP_CHART_TOUR_KEY,
    """
        const/4 t0, 0x0
        return t0
    """,
)
