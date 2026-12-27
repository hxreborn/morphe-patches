/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.deepseek.chat.bubble

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import app.morphe.patches.deepseek.shared.composableKey
import app.morphe.patches.deepseek.shared.paletteColorRead
import app.morphe.patches.deepseek.shared.paletteGroupRead
import com.android.tools.smali.dexlib2.Opcode

private const val BUBBLE_STATE_KEY_INFIX = ":uuid:"

internal object BubbleContentLambdaFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string(BUBBLE_STATE_KEY_INFIX),
        methodCall(opcode = Opcode.INVOKE_STATIC, parameters = listOf("L", "J", "L"), returnType = "L"),
    ),
)

internal object OverflowOverlayFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        composableKey(-0x2d5013fa),
        paletteGroupRead,
        paletteColorRead,
    ),
)

internal object BubbleTextStyleFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        composableKey(0x65a4ad7b),
    ),
)

internal object FontSizePreviewFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        composableKey(-0x1856bb27),
        paletteGroupRead,
        paletteColorRead,
        paletteGroupRead,
        paletteColorRead,
    ),
)
