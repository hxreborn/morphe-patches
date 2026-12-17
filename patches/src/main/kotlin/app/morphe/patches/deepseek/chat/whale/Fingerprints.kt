/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.whale

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object ChatWelcomeLogoFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "I", "L", "L", "Z"),
    filters = listOf(
        string("ChatWelcomeLogo (ChatWelcomeLogo.kt:", StringComparisonType.STARTS_WITH),
        methodCall(
            parameters = listOf("L", "Ljava/lang/Object;", "Landroidx/compose/ui/input/pointer/PointerInputEventHandler;"),
            returnType = "L",
        ),
        opcode(Opcode.IF_EQZ),
        methodCall(parameters = listOf("I"), returnType = "V"),
        methodCall(parameters = listOf("Z"), returnType = "V"),
        methodCall(
            opcodes = listOf(Opcode.INVOKE_STATIC_RANGE),
            parameters = listOf("L", "Ljava/lang/String;", "L", "J", "L", "I", "I"),
            returnType = "V",
        ),
    ),
)

internal object LoadingSpinnerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("I", "I", "J", "L", "L", "Ljava/lang/String;"),
    filters = listOf(
        string("DSLoadingInfiniteTransition", StringComparisonType.EQUALS),
        methodCall(opcodes = listOf(Opcode.INVOKE_STATIC), parameters = listOf("Ljava/lang/String;", "L", "I"), returnType = "L"),
        fieldAccess(opcode = Opcode.SGET_OBJECT),
        methodCall(opcodes = listOf(Opcode.INVOKE_STATIC), parameters = listOf("I", "I", "L", "I"), returnType = "L"),
        methodCall(opcodes = listOf(Opcode.INVOKE_STATIC), parameters = listOf("L", "I", "J", "I"), returnType = "L"),
        string("DSLoadingInfiniteTransitionDegrees", StringComparisonType.EQUALS),
        methodCall(
            opcodes = listOf(Opcode.INVOKE_STATIC_RANGE),
            parameters = listOf("L", "F", "F", "L", "Ljava/lang/String;", "L", "I", "I"),
            returnType = "L",
        ),
        fieldAccess(opcode = Opcode.IGET_OBJECT),
        methodCall(name = "getValue"),
        methodCall(definingClass = "Ljava/lang/Number;", name = "floatValue"),
        methodCall(opcodes = listOf(Opcode.INVOKE_STATIC), parameters = listOf("L", "F"), returnType = "L"),
    ),
)
