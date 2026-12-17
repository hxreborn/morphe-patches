/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.commonports

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.netanalyzer.shared.addAppliedPatch
import app.morphe.patches.netanalyzer.shared.EXTENSION_PACKAGE
import app.morphe.patches.netanalyzer.shared.MenuSection
import app.morphe.patches.netanalyzer.shared.addMenuEntry
import app.morphe.patches.netanalyzer.shared.addToolbarAction
import app.morphe.patches.netanalyzer.shared.emptyGroupSlot
import app.morphe.patches.netanalyzer.shared.patchesMenuPatch
import app.morphe.patches.netanalyzer.shared.toolbarActionsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.extension.netanalyzerCommonPortsListExtensionPatch

private const val COMMON_PORTS_ACTIVITY = "$EXTENSION_PACKAGE.commonports.CommonPortsActivity"

@Suppress("unused")
val commonPortsPatch: Patch = patch(
    name = "Common ports list",
    description = "Adds an editor for the ports the Common port scan checks.",
) {
    dependsOn(netanalyzerCommonPortsListExtensionPatch)
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(toolbarActionsPatch, patchesMenuPatch)

    execute {
        addAppliedPatch(commonPortsPatch)
        addToolbarAction(emptyGroupSlot("PortscanSettingsRow"), "Edit", COMMON_PORTS_ACTIVITY)
        addMenuEntry(MenuSection.SETTINGS, "Common Ports", COMMON_PORTS_ACTIVITY)
    }
}
