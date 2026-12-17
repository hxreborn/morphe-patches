/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.lanhistory

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.netanalyzer.shared.addAppliedPatch
import app.morphe.patches.netanalyzer.shared.EXTENSION_PACKAGE
import app.morphe.patches.netanalyzer.shared.FEATURES_CLASS
import app.morphe.patches.netanalyzer.shared.MainActivityOnCreateFingerprint
import app.morphe.patches.netanalyzer.shared.MaterialIcons
import app.morphe.patches.netanalyzer.shared.MenuSection
import app.morphe.patches.netanalyzer.shared.addFeatureActivity
import app.morphe.patches.netanalyzer.shared.addMenuEntry
import app.morphe.patches.netanalyzer.shared.addToolbarIcon
import app.morphe.patches.netanalyzer.shared.emptyGroupSlot
import app.morphe.patches.netanalyzer.shared.lanScanObserverPatch
import app.morphe.patches.netanalyzer.shared.toolbarActionsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.extension.netanalyzerHistoryRowsExtensionPatch
import app.morphe.patches.shared.misc.extension.netanalyzerLanScanHistoryExtensionPatch

private const val LAN_HISTORY_ACTIVITY = "$EXTENSION_PACKAGE.lanhistory.LanHistoryActivity"

@Suppress("unused")
val lanScanHistoryPatch: Patch = patch(
    name = "LAN scan history",
    description = "Saves each finished LAN scan and its devices, lets you star, delete or clear saved scans, " +
        "and scans a custom IP range.",
) {
    dependsOn(netanalyzerHistoryRowsExtensionPatch, netanalyzerLanScanHistoryExtensionPatch)
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(toolbarActionsPatch, lanScanObserverPatch)

    execute {
        addAppliedPatch(lanScanHistoryPatch)
        addToolbarIcon(emptyGroupSlot("LanScanMenu"), "history", MaterialIcons.HISTORY, "History", LAN_HISTORY_ACTIVITY)
        addMenuEntry(MenuSection.NETWORK, "LAN Scan History", LAN_HISTORY_ACTIVITY)
        addFeatureActivity("$EXTENSION_PACKAGE.lanhistory.LanScanResultsActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.lan.LanDeviceActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.lan.LanCustomNameActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.lan.WakeOnLanActivity")
        MainActivityOnCreateFingerprint.method.addInstructions(
            0,
            "invoke-static { }, $FEATURES_CLASS->enableLanScanHistory()V",
        )
    }
}
