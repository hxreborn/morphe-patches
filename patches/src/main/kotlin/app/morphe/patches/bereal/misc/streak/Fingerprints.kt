/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.bereal.misc.streak

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object StreakRecoveryOfferEligibleToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Eligible(offerId="),
)

internal object ComebackRecoveryToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Comeback(offer="),
)

internal fun comebackRecoveryCreationFingerprint(comebackType: String, none: FieldReference) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        fieldAccess(reference = none, opcode = Opcode.SGET_OBJECT),
        newInstance(comebackType),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            definingClass = comebackType,
            name = "<init>",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal object StreakSaveOfferEligibleToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("Eligible(currentStreak="),
)

internal fun eligibilityCheckFingerprint(eligibleType: String) = Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(newInstance(eligibleType)),
)

internal fun notEligibleSingletonFingerprint(eligibleInterfaces: List<String>) = Fingerprint(
    name = "<clinit>",
    interfaces = eligibleInterfaces,
    filters = listOf(fieldAccess(definingClass = "this", opcode = Opcode.SPUT_OBJECT)),
)

internal fun notEligibleReadFingerprint(notEligible: FieldReference) = Fingerprint(
    filters = listOf(fieldAccess(reference = notEligible, opcode = Opcode.SGET_OBJECT)),
)
