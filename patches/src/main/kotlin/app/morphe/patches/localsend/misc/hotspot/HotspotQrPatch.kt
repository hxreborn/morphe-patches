/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.localsend.misc.hotspot

import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.localsend.misc.MENU_STYLE
import app.morphe.patches.localsend.misc.application
import app.morphe.patches.localsend.misc.children
import app.morphe.patches.localsend.misc.settings.markPatchApplied
import app.morphe.patches.localsend.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.localsendHotspotExtensionPatch
import app.morphe.patches.shared.misc.requireStandardInstall
import app.morphe.util.ResourceGroup
import app.morphe.util.adoptChild
import app.morphe.util.copyResources
import org.w3c.dom.Document

private const val HOTSPOT_ACTIVITY = "app.hxreborn.extension.localsend.hotspot.HotspotActivity"
private const val CHANGE_WIFI_STATE_PERMISSION = "android.permission.CHANGE_WIFI_STATE"
private const val COARSE_LOCATION_PERMISSION = "android.permission.ACCESS_COARSE_LOCATION"
private const val FINE_LOCATION_PERMISSION = "android.permission.ACCESS_FINE_LOCATION"
private const val NEARBY_WIFI_PERMISSION = "android.permission.NEARBY_WIFI_DEVICES"
private const val LAST_LOCATION_PERMISSION_SDK = "32"
private const val NEVER_FOR_LOCATION = "neverForLocation"

private fun Document.declareHotspotComponents() {
    val declared = documentElement.children("uses-permission").map { it.getAttribute("android:name") }.toSet()
    if (CHANGE_WIFI_STATE_PERMISSION !in declared) {
        documentElement.adoptChild("uses-permission") { setAttribute("android:name", CHANGE_WIFI_STATE_PERMISSION) }
    }
    listOf(COARSE_LOCATION_PERMISSION, FINE_LOCATION_PERMISSION).filterNot(declared::contains).forEach { permission ->
        documentElement.adoptChild("uses-permission") {
            setAttribute("android:name", permission)
            setAttribute("android:maxSdkVersion", LAST_LOCATION_PERMISSION_SDK)
        }
    }
    documentElement.adoptChild("uses-permission") {
        setAttribute("android:name", NEARBY_WIFI_PERMISSION)
        setAttribute("android:usesPermissionFlags", NEVER_FOR_LOCATION)
    }
    val application = application()
    application.adoptChild("activity") {
        setAttribute("android:name", HOTSPOT_ACTIVITY)
        setAttribute("android:exported", "false")
        setAttribute("android:theme", "@style/$MENU_STYLE")
    }
}

@Suppress("unused")
val hotspotQrPatch: Patch = patch(
    name = "Share over hotspot",
    description = "Starts a hotspot on this phone and shows a QR code that the other device scans to join. " +
        "Two phones then share files where there is no Wi-Fi network.",
) {
    compatibleWith(AppCompatibilities.LOCALSEND)
    availability(requireStandardInstall)
    dependsOn(localsendHotspotExtensionPatch, addResourcesPatch, patchesSettingsPatch)

    execute {
        addAppResources("localsend")
        copyResources("localsend", ResourceGroup("drawable", "hx_localsend_ic_hotspot.xml"))
        markPatchApplied("hotspotQr", hotspotQrPatch)
        document("AndroidManifest.xml").use { it.declareHotspotComponents() }
    }
}
