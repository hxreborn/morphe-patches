/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.zerocleaner.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object PremiumKeyFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("is_premium"),
        methodCall(name = "<init>", parameters = listOf("Ljava/lang/String;")),
        fieldAccess(opcode = Opcode.SPUT_OBJECT),
    ),
)

internal fun premiumStateReadFingerprint(premiumKey: FieldReference) = Fingerprint(
    filters = listOf(
        fieldAccess(reference = premiumKey, opcode = Opcode.SGET_OBJECT),
        methodCall(definingClass = "Ljava/lang/Boolean;", name = "booleanValue", returnType = "Z"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        methodCall(
            definingClass = "Ljava/lang/Boolean;",
            name = "valueOf",
            parameters = listOf("Z"),
            returnType = "Ljava/lang/Boolean;",
        ),
        methodCall(
            name = "setValue",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
        ),
    ),
)

internal fun premiumStateResetFingerprint(premiumState: FieldReference) = Fingerprint(
    filters = listOf(
        fieldAccess(reference = premiumState, opcode = Opcode.IGET_OBJECT),
        fieldAccess(
            definingClass = "Ljava/lang/Boolean;",
            name = "FALSE",
            type = "Ljava/lang/Boolean;",
            opcode = Opcode.SGET_OBJECT,
            location = MatchAfterImmediately(),
        ),
        methodCall(
            name = "setValue",
            parameters = listOf("Ljava/lang/Object;"),
            returnType = "V",
            location = MatchAfterImmediately(),
        ),
    ),
)

internal fun premiumStateInitializerFingerprint(premiumState: FieldReference) = Fingerprint(
    name = "<init>",
    filters = listOf(fieldAccess(reference = premiumState, opcode = Opcode.IPUT_OBJECT)),
)

internal fun adInitializationFingerprint(premiumState: FieldReference) = Fingerprint(
    definingClass = premiumState.definingClass,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        fieldAccess(
            definingClass = "this",
            type = "Ljava/util/concurrent/atomic/AtomicBoolean;",
            opcode = Opcode.IGET_OBJECT,
        ),
        methodCall(
            definingClass = "Ljava/util/concurrent/atomic/AtomicBoolean;",
            name = "compareAndSet",
            parameters = listOf("Z", "Z"),
            returnType = "Z",
        ),
    ),
)

internal object ConsentResultFingerprint : Fingerprint(
    name = "<clinit>",
    filters = listOf(
        string("ALLOWED_TEMPORARY"),
        fieldAccess(definingClass = "this", opcode = Opcode.SPUT_OBJECT),
        string("DENIED"),
        fieldAccess(definingClass = "this", opcode = Opcode.SPUT_OBJECT),
    ),
)

internal fun consentResultDecisionFingerprint(consentDenied: FieldReference) = Fingerprint(
    filters = listOf(fieldAccess(reference = consentDenied, opcode = Opcode.SGET_OBJECT)),
)
