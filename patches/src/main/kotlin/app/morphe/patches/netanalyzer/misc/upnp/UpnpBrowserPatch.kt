/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.upnp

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
val upnpBrowserPatch: Patch = patch(
    name = "UPnP browser",
    description = "Lists the UPnP devices on the Wi-Fi network with their model, manufacturer, embedded " +
        "devices and services.",
) {
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(patchesMenuPatch)

    execute {
        addAppliedPatch(upnpBrowserPatch)
        addMenuEntry(MenuSection.NETWORK, "UPnP Browser", "$EXTENSION_PACKAGE.upnp.UpnpActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.upnp.UpnpServicesActivity")
    }
}
