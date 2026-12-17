/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.theme.accent

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.Opcode

private const val ARGB_SHIFT = 32

internal object ColorToArgbFingerprint : Fingerprint(
    isStatic = true,
    returnType = "I",
    parameters = listOf("J"),
    filters = listOf(
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("J", "L"), returnType = "J"),
        opcode(Opcode.MOVE_RESULT_WIDE, MatchAfterImmediately()),
        literal(ARGB_SHIFT, listOf(Opcode.CONST_16), MatchAfterImmediately()),
        opcode(Opcode.USHR_LONG_2ADDR, MatchAfterImmediately()),
        opcode(Opcode.LONG_TO_INT, MatchAfterImmediately()),
        opcode(Opcode.RETURN, MatchAfterImmediately()),
    ),
)
