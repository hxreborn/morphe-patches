/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.glassify.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.opcode
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

internal object SecureModelToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("SecureModel(isProUser="),
    filters = listOf(
        fieldAccess(definingClass = "this", opcode = Opcode.IGET_BOOLEAN),
    ),
)

internal object ProUserGetterFingerprint : Fingerprint(
    classFingerprint = SecureModelToStringFingerprint,
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        fieldAccess(
            reference = {
                val (proUserRead) = SecureModelToStringFingerprint.instructionMatches
                proUserRead.instruction.getReference<FieldReference>()!!
            },
        ),
        opcode(Opcode.RETURN, location = MatchAfterImmediately()),
    ),
)
