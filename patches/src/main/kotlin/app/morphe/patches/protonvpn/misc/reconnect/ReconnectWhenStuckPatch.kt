/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.reconnect

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.protonvpn.misc.connection.ConnectionManagerConnectFingerprint
import app.morphe.patches.protonvpn.misc.connection.VPN_STATE
import app.morphe.patches.protonvpn.misc.connection.hookDisconnecting
import app.morphe.patches.protonvpn.misc.connection.hookUserDisconnect
import app.morphe.patches.protonvpn.misc.connection.hookVpnState
import app.morphe.patches.protonvpn.misc.connection.vpnConnectionPatch
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonVpnReconnectExtensionPatch
import app.morphe.patches.shared.misc.fillAppliedPatch
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.smali.descriptor
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceStub

private const val RECONNECT_PACKAGE = "Lapp/hxreborn/extension/protonvpn/reconnect/"
private const val STUCK_RECONNECT = "${RECONNECT_PACKAGE}StuckReconnect;"
private const val VPN_ERROR = "${VPN_STATE}Error;"
private val CONNECTING_STATES =
    listOf("ScanningPorts", "CheckingAvailability", "WaitingForNetwork", "Connecting", "Reconnecting")

private fun replaceStateStubs() {
    val errorType = classDefBy(VPN_ERROR).fields.single { it.type == ErrorTypeFingerprint.classDef.type }
    val typeChecks = CONNECTING_STATES.joinToString("\n") {
        "instance-of v0, p0, $VPN_STATE$it;\nif-nez v0, :connecting"
    }

    mutableClassDefBy(STUCK_RECONNECT).apply {
        replaceStub("isConnecting", 2, "$typeChecks\n:connecting\nreturn v0")
        replaceStub(
            "errorType",
            2,
            """
                instance-of v0, p0, $VPN_ERROR
                if-nez v0, :error
                const/4 v0, 0x0
                return-object v0
                :error
                check-cast p0, $VPN_ERROR
                iget-object v0, p0, ${descriptor(errorType)}
                invoke-virtual { v0 }, Ljava/lang/Enum;->name()Ljava/lang/String;
                move-result-object v0
                return-object v0
            """,
        )
    }
}

@Suppress("unused")
val reconnectWhenStuckPatch: Patch = patch(
    name = "Reconnect when stuck",
    description = "Connects again when the VPN hangs on Connecting for 20 seconds, up to three times per network. " +
        "Traffic may bypass the VPN for about a second each time.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, vpnConnectionPatch, protonVpnReconnectExtensionPatch)

    execute {
        fillAppliedPatch(VPN_SETTINGS_CLASS, "reconnectWhenStuck", reconnectWhenStuckPatch)
        forwardStub(VPN_SETTINGS_CLASS, "addStuckReconnectRow", "${RECONNECT_PACKAGE}StuckReconnectRow;")
        replaceStateStubs()

        ConnectionManagerConnectFingerprint.method
            .addInstructions(0, "invoke-static { p0 }, $STUCK_RECONNECT->onConnect(Ljava/lang/Object;)V")
        hookVpnState("$STUCK_RECONNECT->onState(Ljava/lang/Object;)V")
        hookUserDisconnect("$STUCK_RECONNECT->onUserDisconnect()V")
        hookDisconnecting("$STUCK_RECONNECT->onDisconnecting(Ljava/lang/Object;)V")
    }
}
