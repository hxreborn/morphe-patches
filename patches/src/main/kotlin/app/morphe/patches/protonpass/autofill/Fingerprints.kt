/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.autofill

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private object AutofillDataToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("AutofillData(assistInfo=", ", isDangerousAutofill="),
)

internal object AutofillDataConstructorFingerprint : Fingerprint(
    classFingerprint = AutofillDataToStringFingerprint,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.lastOrNull() == "Z" },
)

internal object SaveExcludedPackagesFingerprint : Fingerprint(
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, type = "Ljava/util/Set;"),
        methodCall(smali = "Ljava/util/Set;->contains(Ljava/lang/Object;)Z", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, location = MatchAfterImmediately()),
    ),
    strings = listOf("Not adding saveInfo because is only password and is browser"),
)
