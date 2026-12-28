/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.gammascan.quicksettings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.gammaScanQuickSettingsTileExtensionPatch
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.util.ResourceGroup
import app.morphe.util.adoptChild
import app.morphe.util.copyResources
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val TILE_SERVICE = "app.hxreborn.extension.gammascan.quicksettings.ScannerTileService"
private const val TILE_ICON = "hx_gammascan_ic_tile"
private const val TILE_LABEL = "@string/drawer_entry_scan"

internal fun Document.declareScannerTile() {
    (getElementsByTagName("application").item(0) as Element).adoptChild("service") {
        setAttribute("android:name", TILE_SERVICE)
        setAttribute("android:exported", "true")
        setAttribute("android:permission", "android.permission.BIND_QUICK_SETTINGS_TILE")
        setAttribute("android:label", TILE_LABEL)
        setAttribute("android:icon", "@drawable/$TILE_ICON")
        adoptChild("intent-filter") {
            adoptChild("action") {
                setAttribute("android:name", "android.service.quicksettings.action.QS_TILE")
            }
        }
    }
}

@Suppress("unused")
val quickSettingsTilePatch = patch(
    name = "Quick Settings tile",
    description = "Adds a Scan tile to Quick Settings that opens the scanner.",
    default = false,
) {
    compatibleWith(AppCompatibilities.GAMMA_SCAN)
    availability(requireStandardInstall)
    dependsOn(gammaScanQuickSettingsTileExtensionPatch)

    execute {
        copyResources("gammascan", ResourceGroup("drawable", "$TILE_ICON.xml"))
        document("AndroidManifest.xml").use { it.declareScannerTile() }
    }
}
