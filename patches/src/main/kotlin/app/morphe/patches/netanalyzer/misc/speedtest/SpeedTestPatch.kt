/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.speedtest

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.netanalyzer.shared.addAppliedPatch
import app.morphe.patches.netanalyzer.shared.EXTENSION_PACKAGE
import app.morphe.patches.netanalyzer.shared.MenuSection
import app.morphe.patches.netanalyzer.shared.addFeatureActivity
import app.morphe.patches.netanalyzer.shared.addMenuEntry
import app.morphe.patches.netanalyzer.shared.patchesMenuPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.extension.netanalyzerChannelUsageActivityExtensionPatch
import app.morphe.patches.shared.misc.extension.netanalyzerChartViewExtensionPatch
import app.morphe.patches.shared.misc.extension.netanalyzerSpeedTestExtensionPatch

@Suppress("unused")
val speedTestPatch: Patch = patch(
    name = "Speed test",
    description = "Adds an internet speed test with download and upload charts and a test history.",
) {
    dependsOn(netanalyzerChannelUsageActivityExtensionPatch, netanalyzerChartViewExtensionPatch, netanalyzerSpeedTestExtensionPatch)
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(patchesMenuPatch)

    execute {
        addAppliedPatch(speedTestPatch)
        addMenuEntry(MenuSection.TOOLS, "Speed Test", "$EXTENSION_PACKAGE.speedtest.SpeedTestActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.speedtest.SpeedHistoryActivity")
    }
}
