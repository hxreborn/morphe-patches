/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonvpn.misc.netshield

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.anyInstruction
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.patch.classDefBy
import app.morphe.patches.protonvpn.misc.restrictions.freeUserCheckFingerprint
import com.android.tools.smali.dexlib2.Opcode

private const val NETSHIELD_AVAILABILITY_READ_DISTANCE = 3
private const val NETSHIELD_RESET_READ_DISTANCE = 8
private const val STATS_POLL_NEGATION_DISTANCE = 3
private const val NETSHIELD_PROPERTY = "NetShield"
private const val LOCAL_USER_SETTINGS = "Lcom/protonvpn/android/settings/data/LocalUserSettings;"

internal object NetShieldAvailabilityEnumFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("AVAILABLE", "UPGRADE_VPN_PLUS"),
)

internal fun netShieldAvailabilityFingerprint(): Fingerprint {
    val netShieldAvailability = NetShieldAvailabilityEnumFingerprint.originalClassDef.type
    return freeUserCheckFingerprint(
        followingFilters = arrayOf(
            fieldAccess(
                opcode = Opcode.SGET_OBJECT,
                definingClass = netShieldAvailability,
                type = netShieldAvailability,
                location = MatchAfterWithin(NETSHIELD_AVAILABILITY_READ_DISTANCE),
            ),
        ),
    )
}

internal fun netShieldResetFingerprint(): Fingerprint {
    val netShieldGetters = classDefBy(LOCAL_USER_SETTINGS).methods.filter {
        NETSHIELD_PROPERTY in it.name && it.parameterTypes.isEmpty() && it.returnType != "V"
    }
    val netShieldReads = netShieldGetters.map { methodCall(it) } +
        netShieldGetters.filter { it.returnType.startsWith("L") }.map { checkCast(it.returnType) }
    return freeUserCheckFingerprint(
        strings = listOf("reset default profile: "),
        followingFilters = arrayOf(
            anyInstruction(*netShieldReads.toTypedArray(), location = MatchAfterWithin(NETSHIELD_RESET_READ_DISTANCE)),
        ),
    )
}

internal fun netShieldStatsPollFingerprint() = freeUserCheckFingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "L"),
    followingFilters = arrayOf(
        anyInstruction(
            opcode(Opcode.XOR_INT_LIT8),
            opcode(Opcode.XOR_INT_2ADDR),
            location = MatchAfterWithin(STATS_POLL_NEGATION_DISTANCE),
        ),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "valueOf",
            parameters = listOf("Z"),
            location = MatchAfterImmediately(),
        ),
    ),
)
