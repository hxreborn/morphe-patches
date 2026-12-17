/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.bonjour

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

@Suppress("unused")
val bonjourBrowserPatch: Patch = patch(
    name = "Bonjour browser",
    description = "Lists the Bonjour services announced on the Wi-Fi network, grouped by type, with each " +
        "service's host, address, port and TXT records.",
) {
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(patchesMenuPatch)

    execute {
        addAppliedPatch(bonjourBrowserPatch)
        addMenuEntry(MenuSection.NETWORK, "Bonjour Browser", "$EXTENSION_PACKAGE.bonjour.BonjourActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.bonjour.BonjourServiceActivity")
    }
}
