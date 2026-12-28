/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.ipaddress

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonvpn.misc.restrictions.filterConstructorProperty
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonVpnIpAddressExtensionPatch
import app.morphe.patches.shared.misc.fillAppliedPatch
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.smali.forwardStub
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val IP_ADDRESS_PACKAGE = "Lapp/hxreborn/extension/protonvpn/ipaddress/"
private const val DISPLAYED_ADDRESS =
    "${IP_ADDRESS_PACKAGE}RealIpAddress;->displayedAddress(Ljava/lang/String;)Ljava/lang/String;"

@Suppress("unused")
val hideRealIpAddressPatch: Patch = patch(
    name = "Hide real IP address",
    description = "Shows dots instead of your real IP address while disconnected or connecting.",
    default = false,
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, protonVpnIpAddressExtensionPatch)

    execute {
        fillAppliedPatch(VPN_SETTINGS_CLASS, "hideRealIpAddress", hideRealIpAddressPatch)
        forwardStub(VPN_SETTINGS_CLASS, "addRealIpAddressRow", "${IP_ADDRESS_PACKAGE}RealIpAddressRow;")

        filterConstructorProperty(LocationTextToStringFingerprint, "ip", DISPLAYED_ADDRESS)

        tvRealIpAddressFingerprint().match().run {
            val (_, realAddress) = instructionMatches
            val register = realAddress.getInstruction<OneRegisterInstruction>().registerA
            method.addInstructions(
                realAddress.index + 1,
                """
                    invoke-static { v$register }, $DISPLAYED_ADDRESS
                    move-result-object v$register
                """,
            )
        }
    }
}
