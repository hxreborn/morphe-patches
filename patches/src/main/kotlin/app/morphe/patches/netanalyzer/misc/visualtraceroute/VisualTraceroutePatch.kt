/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.visualtraceroute

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.netanalyzer.shared.addAppliedPatch
import app.morphe.patches.netanalyzer.shared.EXTENSION_PACKAGE
import app.morphe.patches.netanalyzer.shared.MaterialIcons
import app.morphe.patches.netanalyzer.shared.MenuSection
import app.morphe.patches.netanalyzer.shared.addFeatureActivity
import app.morphe.patches.netanalyzer.shared.addMenuEntry
import app.morphe.patches.netanalyzer.shared.addToolbarIcon
import app.morphe.patches.netanalyzer.shared.emptyGroupSlot
import app.morphe.patches.netanalyzer.shared.hostToolsPatch
import app.morphe.patches.netanalyzer.shared.toolbarActionsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.extension.netanalyzerVisualTracerouteExtensionPatch

private const val VISUAL_TRACEROUTE_ACTIVITY = "$EXTENSION_PACKAGE.visualtraceroute.VisualTracerouteActivity"

@Suppress("unused")
val visualTraceroutePatch: Patch = patch(
    name = "Visual traceroute",
    description = "Shows the hops of the current or last traceroute on an OpenStreetMap map. " +
        "Map tiles load from tile.openstreetmap.org.",
) {
    dependsOn(netanalyzerVisualTracerouteExtensionPatch)
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(toolbarActionsPatch, hostToolsPatch)

    execute {
        addAppliedPatch(visualTraceroutePatch)
        addToolbarIcon(emptyGroupSlot("ToolsTracerouteMenu"), "map", MaterialIcons.MAP, "Visual", VISUAL_TRACEROUTE_ACTIVITY)
        addMenuEntry(MenuSection.TOOLS, "Visual Traceroute", VISUAL_TRACEROUTE_ACTIVITY)
        addFeatureActivity("$EXTENSION_PACKAGE.hostdetails.ProbeDetailsActivity")
    }
}
