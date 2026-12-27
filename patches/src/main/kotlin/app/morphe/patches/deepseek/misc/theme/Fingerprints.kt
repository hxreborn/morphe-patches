/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.misc.theme

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patches.deepseek.shared.composableKey
import com.android.tools.smali.dexlib2.Opcode

internal object ForceDarkPaletteFingerprint : Fingerprint(
    filters = listOf(
        composableKey(0x7b211bf1),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = emptyList(), returnType = "L"),
    ),
)
