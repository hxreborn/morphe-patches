/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.network

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.localsend.misc.MENU_STYLE
import app.morphe.patches.localsend.misc.application
import app.morphe.patches.localsend.misc.settings.markPatchApplied
import app.morphe.patches.localsend.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.localsendNetworkExtensionPatch
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.util.ResourceGroup
import app.morphe.util.adoptChild
import app.morphe.util.copyResources

private const val NETWORK_ACTIVITY = "app.hxreborn.extension.localsend.network.NetworkAddressesActivity"

@Suppress("unused")
val networkAddressesPatch: Patch = patch(
    name = "Show all network addresses",
    description = "Adds a row in hxreborn patches that lists each address of this device with its port and " +
        "network name. Each address has a copy button.",
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    availability(requireStandardInstall)
    dependsOn(localsendNetworkExtensionPatch, addResourcesPatch, patchesSettingsPatch)

    execute {
        addAppResources("localsend")
        markPatchApplied("networkAddresses", networkAddressesPatch)
        copyResources("localsend", ResourceGroup("drawable", "hx_localsend_ic_network.xml"))
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.application()
            application.adoptChild("activity") {
                setAttribute("android:name", NETWORK_ACTIVITY)
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@style/$MENU_STYLE")
            }
        }
    }
}
