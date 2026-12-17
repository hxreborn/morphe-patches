/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.models

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.opcode
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val MODEL_CONFIG_PRESENT_FIELDS = 131231

internal object ModelConfigConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.SYNTHETIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Z",
        "Z",
        "Ljava/lang/Integer;",
        "L",
        "L",
        "L",
        "L",
        "L",
        "Ljava/lang/String;",
        "Ljava/util/List;",
        "Ljava/util/List;",
        "L",
        "Ljava/lang/Integer;",
        "Ljava/lang/Integer;",
    ),
    filters = listOf(
        literal(MODEL_CONFIG_PRESENT_FIELDS),
        opcode(Opcode.RETURN_VOID),
    ),
)
