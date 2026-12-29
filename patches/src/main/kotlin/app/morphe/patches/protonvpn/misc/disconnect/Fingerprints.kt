/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.disconnect

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import app.morphe.patches.protonvpn.misc.connection.ConnectionManagerConnectFingerprint
import com.android.tools.smali.dexlib2.Opcode

internal object SaveVpnStateFingerprint : Fingerprint(
    filters = listOf(
        string("VpnStateMonitor.VPN_STATE_NAME"),
        fieldAccess(opcode = Opcode.IGET_OBJECT, type = "Ljava/lang/String;", location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object LogoutTriggerFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(string("log out")),
)

internal fun disconnectBlockingFingerprint(triggerType: String) = Fingerprint(
    classFingerprint = ConnectionManagerConnectFingerprint,
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf(triggerType, "L", "L"),
)
