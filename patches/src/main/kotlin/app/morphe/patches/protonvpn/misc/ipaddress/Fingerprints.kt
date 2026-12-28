/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.ipaddress

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patches.protonvpn.misc.anchors.ToStringFingerprint
import com.android.tools.smali.dexlib2.Opcode

internal object LocationTextToStringFingerprint : ToStringFingerprint("LocationText(country=")

internal object TvVpnViewStateToStringFingerprint : ToStringFingerprint("VpnViewState(vpnStatus=")

internal fun tvRealIpAddressFingerprint() = Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            definingClass = "Lcom/protonvpn/android/vpn/VpnState\$Connected;",
            opcode = Opcode.SGET_OBJECT,
        ),
        opcode(Opcode.MOVE_OBJECT, MatchAfterWithin(8)),
        opcode(Opcode.NEW_INSTANCE, MatchAfterImmediately()),
        methodCall(
            definingClass = TvVpnViewStateToStringFingerprint.originalClassDef.type,
            name = "<init>",
            location = MatchAfterImmediately(),
        ),
    ),
)
