/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.shared.misc.pepper.time

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val STRING_BUILDER = "Ljava/lang/StringBuilder;"
private const val DAY_MILLIS = 86_400_000L
private const val HOUR_MILLIS = 3_600_000L

private val BRANCHING_TIME_OPCODES = setOf(Opcode.PACKED_SWITCH, Opcode.CONST_WIDE_32)

private val clearsText = methodCall(definingClass = STRING_BUILDER, name = "setLength")

internal object RelativePastTimeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("J", STRING_BUILDER),
    filters = listOf(
        clearsText,
        methodCall(parameters = listOf("L", STRING_BUILDER, "J", "J", "J"), returnType = "V"),
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.none { it.opcode in BRANCHING_TIME_OPCODES } == true
    },
)

internal object RelativeThenAbsoluteTimeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("J", STRING_BUILDER),
    filters = listOf(
        clearsText,
        literal(DAY_MILLIS),
        literal(HOUR_MILLIS),
        methodCall(parameters = listOf("L", STRING_BUILDER, "J", "J"), returnType = "V"),
    ),
)
