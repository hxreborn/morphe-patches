/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.lan

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.netanalyzer.shared.addAppliedPatch
import app.morphe.patches.netanalyzer.shared.EXTENSION_PACKAGE
import app.morphe.patches.netanalyzer.shared.FEATURES_CLASS
import app.morphe.patches.netanalyzer.shared.addFeatureActivity
import app.morphe.patches.netanalyzer.shared.patchesMenuPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import com.android.tools.smali.dexlib2.AccessFlags

private const val DEVICE_CALLBACK_ARGUMENTS = 3

@Suppress("unused")
val lanDeviceDetailsPatch: Patch = patch(
    name = "LAN device details",
    description = "Adds a details page for each device in the LAN scan with its names, Wake on LAN, " +
        "Bonjour and UPnP services and web interface, plus text and CSV export of the scan.",
) {
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(patchesMenuPatch)

    execute {
        addAppliedPatch(lanDeviceDetailsPatch)
        addFeatureActivity("$EXTENSION_PACKAGE.lan.LanDeviceActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.lan.WakeOnLanActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.bonjour.BonjourActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.bonjour.BonjourServiceActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.upnp.UpnpActivity")
        addFeatureActivity("$EXTENSION_PACKAGE.upnp.UpnpServicesActivity")

        val screen = LanScanScreenFingerprint.method
        val callbackIndex = screen.parameterTypes.indexOfFirst { type ->
            val definition = classDefByOrNull(type.toString())
            definition != null && AccessFlags.INTERFACE.isSet(definition.accessFlags) &&
                definition.methods.any { method ->
                    AccessFlags.ABSTRACT.isSet(method.accessFlags) &&
                        method.parameterTypes.size == DEVICE_CALLBACK_ARGUMENTS
                }
        }
        if (callbackIndex < 0) throw PatchException("$LAN_SCAN_SCREEN takes no device callback")
        val callbackType = screen.parameterTypes[callbackIndex]

        screen.addInstructions(
            0,
            """
                const-class v0, $callbackType
                invoke-static { v0, p$callbackIndex }, $FEATURES_CLASS->wrapLanDeviceClick(Ljava/lang/Class;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p$callbackIndex
                check-cast p$callbackIndex, $callbackType
            """,
        )
    }
}
