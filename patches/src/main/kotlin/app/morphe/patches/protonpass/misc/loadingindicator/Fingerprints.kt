/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.misc.loadingindicator

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val OBJECT = "Ljava/lang/Object;"

internal object PullRefreshContentFingerprint : Fingerprint(
    name = "invoke",
    returnType = OBJECT,
    parameters = listOf(OBJECT, OBJECT, OBJECT),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf("F", "I", "I", "I", "J", "J", "L", "L"),
            returnType = "V",
        ),
        methodCall(
            opcode = Opcode.INVOKE_STATIC_RANGE,
            parameters = listOf("L", "J", "L", "L", "I"),
            returnType = "V",
        ),
    ),
)

internal object PullRefreshProgressFingerprint : Fingerprint(
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = emptyList(), returnType = "F"),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        fieldAccess(opcode = Opcode.IGET_OBJECT, location = MatchAfterImmediately()),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = emptyList(), returnType = "F", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
        opcode(Opcode.DIV_FLOAT_2ADDR, MatchAfterWithin(0)),
    ),
)

internal fun pullRefreshIndicatorSizeFingerprint(indicatorClass: String) = Fingerprint(
    definingClass = indicatorClass,
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, type = "F"),
        methodCall(
            opcode = Opcode.INVOKE_STATIC,
            parameters = listOf("L", "F"),
            returnType = "L",
            location = MatchAfterImmediately(),
        ),
    ),
)

private object EmbeddedViewLookupFingerprint : Fingerprint(
    strings = listOf("Could not fetch interop view"),
)

private fun Method.callsOwnClassWithSameParameters(): Boolean = (implementation?.instructions ?: emptyList()).any { instruction ->
    val reference = (instruction as? ReferenceInstruction)?.reference
    reference is MethodReference && reference.definingClass == definingClass &&
        reference.parameterTypes.map(CharSequence::toString) == parameterTypes.map(CharSequence::toString)
}

internal object AndroidViewFingerprint : Fingerprint(
    classFingerprint = EmbeddedViewLookupFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("L", "L", "L", "L", "I"),
    custom = { method, _ ->
        method.parameterTypes[0] == method.parameterTypes[2] && !method.callsOwnClassWithSameParameters()
    },
)
