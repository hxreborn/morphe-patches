/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.wifi

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patches.protonvpn.misc.connection.ConnectionManagerConnectFingerprint
import app.morphe.patches.protonvpn.misc.settings.APPLICATION_CLASS
import com.android.tools.smali.dexlib2.Opcode

private const val CONNECT_WINDOW = 12

internal const val QUICK_TILE_RECEIVER = "Lcom/protonvpn/android/quicktile/QuickTileActionReceiver;"

internal object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = APPLICATION_CLASS,
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
)

internal object QuickTileReceiverFingerprint : Fingerprint(
    definingClass = QUICK_TILE_RECEIVER,
    name = "onReceive",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    filters = listOf(string("ACTION_CONNECT"), string("ACTION_DISCONNECT")),
)

internal object QuickTileStateFileFingerprint : Fingerprint(
    filters = listOf(string("quick_tile")),
)

internal object QuickTileSignedInFieldFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("isLoggedIn"), string("isAutoOpenForDefaultConnection")),
)

internal object RestoreConnectionFingerprint : Fingerprint(
    classFingerprint = ConnectionManagerConnectFingerprint,
    filters = listOf(
        string("Process restore: "),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            definingClass = "this",
            parameters = listOf("L", "L", "L"),
            returnType = "V",
            location = MatchAfterWithin(CONNECT_WINDOW),
        ),
    ),
)
