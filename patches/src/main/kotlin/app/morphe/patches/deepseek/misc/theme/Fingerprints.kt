/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

internal object ForceDarkPaletteFingerprint : Fingerprint(
    filters = listOf(
        string("com.deepseek.chat.ui.theme.ForceDark (Theme.kt:", StringComparisonType.STARTS_WITH),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = emptyList(), returnType = "L"),
    ),
)
