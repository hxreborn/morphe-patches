/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.misc.theme.accent

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal object ColorPackerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "J",
    parameters = listOf("J"),
    filters = listOf(
        opcode(Opcode.SHL_LONG_2ADDR),
        fieldAccess(opcode = Opcode.SGET, type = "I", location = MatchAfterImmediately()),
        opcode(Opcode.RETURN_WIDE, MatchAfterImmediately()),
    ),
)
