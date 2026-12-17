/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.pingstatistics

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.netanalyzer.shared.addAppliedPatch
import app.morphe.patches.netanalyzer.shared.EXTENSION_PACKAGE
import app.morphe.patches.netanalyzer.shared.MaterialIcons
import app.morphe.patches.netanalyzer.shared.MenuSection
import app.morphe.patches.netanalyzer.shared.addMenuEntry
import app.morphe.patches.netanalyzer.shared.addToolbarIcon
import app.morphe.patches.netanalyzer.shared.emptyGroupSlot
import app.morphe.patches.netanalyzer.shared.hostToolsPatch
import app.morphe.patches.netanalyzer.shared.toolbarActionsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.extension.netanalyzerChartViewExtensionPatch
import app.morphe.patches.shared.misc.extension.netanalyzerPingStatisticsExtensionPatch

private const val PING_STATISTICS_ACTIVITY = "$EXTENSION_PACKAGE.pingstatistics.PingStatisticsActivity"

@Suppress("unused")
val pingStatisticsPatch: Patch = patch(
    name = "Ping statistics",
    description = "Adds a bar chart of the current or last ping's round-trip times with min, median, max " +
        "and lost packets.",
) {
    dependsOn(netanalyzerChartViewExtensionPatch, netanalyzerPingStatisticsExtensionPatch)
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(toolbarActionsPatch, hostToolsPatch)

    execute {
        addAppliedPatch(pingStatisticsPatch)
        addToolbarIcon(emptyGroupSlot("ToolsPingMenu"), "bar_chart", MaterialIcons.BAR_CHART, "Statistics", PING_STATISTICS_ACTIVITY)
        addMenuEntry(MenuSection.TOOLS, "Ping Statistics", PING_STATISTICS_ACTIVITY)
    }
}
