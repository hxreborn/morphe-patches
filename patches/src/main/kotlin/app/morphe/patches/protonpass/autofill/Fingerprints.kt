/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.protonpass.autofill

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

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
