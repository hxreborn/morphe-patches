/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.speechhighlight

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal const val STOCK_SPEECH_HIGHLIGHT = 0x60D1B34FL

internal object SpeechSegmentFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(string("PositionSpeech{type=")),
)

internal fun speechHighlightFingerprint(segment: String) = Fingerprint(
    accessFlags = listOf(AccessFlags.PROTECTED),
    returnType = "V",
    parameters = listOf("L", "Landroid/graphics/RectF;", segment),
    filters = listOf(literal(STOCK_SPEECH_HIGHLIGHT)),
)
