/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.disconnect

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.protonvpn.misc.connection.ConnectionManagerConnectFingerprint
import app.morphe.patches.protonvpn.misc.connection.connectionDisconnectFingerprint
import app.morphe.patches.protonvpn.misc.connection.hookNotificationReceiver
import app.morphe.patches.protonvpn.misc.connection.vpnConnectionPatch
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonVpnDisconnectWarningExtensionPatch
import app.morphe.patches.shared.misc.fillAppliedPatch
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceResourceIdStubs
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction

private const val DISCONNECT_PACKAGE = "Lapp/hxreborn/extension/protonvpn/disconnect/"
private const val DISCONNECT_WARNING = "${DISCONNECT_PACKAGE}DisconnectWarning;"
private const val ON_RECEIVE =
    "$DISCONNECT_WARNING->onReceive(" +
        "Landroid/content/BroadcastReceiver;Landroid/content/Context;Landroid/content/Intent;)V"
private const val VPN_STATE = "Lcom/protonvpn/android/vpn/VpnState\$"

private fun hookDisconnects() {
    val logoutTrigger = LogoutTriggerFingerprint.classDef
    val triggerType = logoutTrigger.superclass
        ?: throw PatchException("The logout trigger ${logoutTrigger.type} has no superclass")
    connectionDisconnectFingerprint(triggerType).method
        .addInstructions(0, "invoke-static { }, $DISCONNECT_WARNING->onUserDisconnect()V")
    disconnectBlockingFingerprint(triggerType).method
        .addInstructions(0, "invoke-static { p1 }, $DISCONNECT_WARNING->onDisconnecting(Ljava/lang/Object;)V")

    replaceTypeChecks(
        mapOf(
            "isConnected" to "${VPN_STATE}Connected;",
            "isDisabled" to "${VPN_STATE}Disabled;",
            "isError" to "${VPN_STATE}Error;",
            "isLogout" to logoutTrigger.type,
        ),
    )
}

private fun replaceTypeChecks(types: Map<String, String>) = mutableClassDefBy(DISCONNECT_WARNING).apply {
    types.forEach { (stub, type) -> replaceStub(stub, 2, "instance-of v0, p0, $type\nreturn v0") }
}

private fun hookVpnState() = SaveVpnStateFingerprint.match().run {
    val (_, nameRead, saveCall) = instructionMatches
    val state = nameRead.getInstruction<TwoRegisterInstruction>().registerB
    method.addInstructions(
        saveCall.index + 1,
        "invoke-static { v$state }, $DISCONNECT_WARNING->onState(Ljava/lang/Object;)V",
    )
}

@Suppress("unused")
val warnWhenVpnDisconnectsPatch: Patch = patch(
    name = "Warn when VPN disconnects",
    description = "Warns you if the VPN ends by itself. " +
        "The notification has a sound and a Reconnect button.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, vpnConnectionPatch, protonVpnDisconnectWarningExtensionPatch, addResourcesPatch)

    execute {
        addAppResources("protonvpn")
        fillAppliedPatch(VPN_SETTINGS_CLASS, "warnWhenVpnDisconnects", warnWhenVpnDisconnectsPatch)
        forwardStub(VPN_SETTINGS_CLASS, "addDisconnectWarningRow", "${DISCONNECT_PACKAGE}DisconnectWarningRow;")
        mutableClassDefBy("${DISCONNECT_PACKAGE}DisconnectNotification;").replaceResourceIdStubs(
            ResourceType.DRAWABLE,
            mapOf("smallIcon" to "ic_vpn_status_disconnected"),
        )

        ConnectionManagerConnectFingerprint.method
            .addInstructions(0, "invoke-static { p0 }, $DISCONNECT_WARNING->onConnect(Ljava/lang/Object;)V")
        hookVpnState()
        hookDisconnects()
        hookNotificationReceiver(ON_RECEIVE)
    }
}
