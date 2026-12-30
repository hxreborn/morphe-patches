/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.wifi

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.resources.addAppResources
import app.morphe.patches.all.misc.resources.addResourcesPatch
import app.morphe.patches.protonvpn.misc.connection.ConnectionManagerConnectFingerprint
import app.morphe.patches.protonvpn.misc.connection.RestoreConnectionFingerprint
import app.morphe.patches.protonvpn.misc.connection.VPN_STATE
import app.morphe.patches.protonvpn.misc.connection.hookNotificationReceiver
import app.morphe.patches.protonvpn.misc.connection.hookUserDisconnect
import app.morphe.patches.protonvpn.misc.connection.hookVpnState
import app.morphe.patches.protonvpn.misc.connection.vpnConnectionPatch
import app.morphe.patches.protonvpn.misc.settings.patchesSettingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.protonVpnWifiConnectExtensionPatch
import app.morphe.patches.shared.misc.fillAppliedPatch
import app.morphe.patches.shared.misc.proton.VPN_SETTINGS_CLASS
import app.morphe.patches.shared.misc.smali.forwardStub
import app.morphe.patches.shared.misc.smali.replaceStub

private const val WIFI_PACKAGE = "Lapp/hxreborn/extension/protonvpn/wifi/"
private const val WIFI_CONNECT = "${WIFI_PACKAGE}WifiConnect;"
private const val ON_RECEIVE =
    "$WIFI_CONNECT->onReceive(" +
        "Landroid/content/BroadcastReceiver;Landroid/content/Context;Landroid/content/Intent;)V"

private fun hookApplicationStart() = ApplicationOnCreateFingerprint.method
    .addInstruction(
        0,
        "invoke-static/range { p0 .. p0 }, $WIFI_CONNECT->onApplicationStart(Landroid/app/Application;)V",
    )

private fun hookConnections() {
    RestoreConnectionFingerprint.match().run {
        method.addInstruction(
            instructionMatches.last().index,
            "invoke-static { }, $WIFI_CONNECT->onConnectionRestore()V",
        )
    }
    ConnectionManagerConnectFingerprint.method
        .addInstruction(0, "invoke-static { p2 }, $WIFI_CONNECT->onConnect(Ljava/lang/Object;)V")
    hookUserDisconnect("$WIFI_CONNECT->onUserDisconnect()V")
}

private fun connectThroughQuickTile() {
    QuickTileReceiverFingerprint.match()
    QuickTileStateFileFingerprint.match()
    QuickTileSignedInFieldFingerprint.match()
    mutableClassDefBy("${WIFI_PACKAGE}DefaultConnection;")
        .replaceStub("quickTileReceiver", 1, "const-class v0, $QUICK_TILE_RECEIVER\nreturn-object v0")
}

@Suppress("unused")
val connectOnWifiPatch: Patch = patch(
    name = "Connect on Wi-Fi",
    description = "Connects the VPN when the phone joins a Wi-Fi network, even with the app closed. " +
        "Can be limited to networks without a password on Android 12 and later. " +
        "Off until turned on in the patches menu.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)
    dependsOn(patchesSettingsPatch, vpnConnectionPatch, protonVpnWifiConnectExtensionPatch, addResourcesPatch)

    execute {
        addAppResources("protonvpn")
        fillAppliedPatch(VPN_SETTINGS_CLASS, "connectOnWifi", connectOnWifiPatch, withDescription = false)
        forwardStub(VPN_SETTINGS_CLASS, "addConnectOnWifiRows", "${WIFI_PACKAGE}WifiConnectRows;")
        mutableClassDefBy(WIFI_CONNECT).replaceStub(
            "isIdleState",
            2,
            listOf("Disabled", "Error", "Loading").joinToString("\n") {
                "instance-of v0, p0, $VPN_STATE$it;\nif-nez v0, :idle"
            } + "\n:idle\nreturn v0",
        )

        connectThroughQuickTile()
        hookApplicationStart()
        hookVpnState("$WIFI_CONNECT->onState(Ljava/lang/Object;)V")
        hookConnections()
        hookNotificationReceiver(ON_RECEIVE)
    }
}
