/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.netanalyzer.misc.devicenames

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.netanalyzer.shared.addAppliedPatch
import app.morphe.patches.netanalyzer.shared.EXTENSION_PACKAGE
import app.morphe.patches.netanalyzer.shared.FEATURES_CLASS
import app.morphe.patches.netanalyzer.shared.addFeatureActivity
import app.morphe.patches.netanalyzer.shared.lanScanObserverPatch
import app.morphe.patches.netanalyzer.shared.registerAtLaunch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.requireArm64
import app.morphe.patches.shared.misc.smali.toJavaClassName

private const val REGISTRATION_SEPARATOR = ";"

@Suppress("unused")
val customDeviceNamesPatch: Patch = patch(
    name = "Custom device names",
    description = "Adds custom names for Wi-Fi networks and LAN devices, shown in the Wi-Fi and LAN lists.",
) {
    compatibleWith(AppCompatibilities.NETWORK_ANALYZER)
    availability(requireArm64)
    dependsOn(lanScanObserverPatch)

    execute {
        addAppliedPatch(customDeviceNamesPatch)
        addFeatureActivity("$EXTENSION_PACKAGE.lan.LanCustomNameActivity")

        val deviceName = LanDeviceNameFingerprint.match()
        val (nameMapRead) = deviceName.instructionMatches
        val nameMap = nameMapRead.fieldReference
        val registration = listOf(nameMap.definingClass.toJavaClassName(), nameMap.name)
            .joinToString(REGISTRATION_SEPARATOR)

        val method = deviceName.method
        method.addInstructions(
            0,
            """
                invoke-static { p0 }, $FEATURES_CLASS->lanDeviceName(Ljava/lang/Object;)Ljava/lang/String;
                move-result-object t0
                if-eqz t0, :original
                return-object t0
            """,
            ExternalLabel("original", method.getInstruction(0)),
        )

        registerAtLaunch("$FEATURES_CLASS->registerDeviceNames(Ljava/lang/String;)V", registration)
    }
}
