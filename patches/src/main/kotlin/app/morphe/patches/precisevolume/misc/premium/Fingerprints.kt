/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.precisevolume.misc.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val PRO_PREFERENCE = "isPro"
private const val PRO_PREFERENCE_VALUE = "So8b0a5IX96CqWEUxrWK6DAjjQcA6C521PCD4Dvf"
private const val RATING_PROMPT_DELAY_MILLIS = 604_800_000L

internal object ProPreferenceReadFingerprint : Fingerprint(
    filters = listOf(
        string(PRO_PREFERENCE),
        string(PRO_PREFERENCE_VALUE),
        methodCall(returnType = "Z", location = MatchAfterImmediately()),
        opcode(Opcode.MOVE_RESULT, MatchAfterImmediately()),
    ),
)

internal object SetProFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    isStatic = true,
    filters = listOf(
        string(PRO_PREFERENCE_VALUE),
        string(PRO_PREFERENCE),
    ),
)

internal object RatingPromptFingerprint : Fingerprint(
    filters = listOf(
        string("startupScript_2_0"),
        literal(RATING_PROMPT_DELAY_MILLIS),
        opcode(Opcode.CMP_LONG, MatchAfterImmediately()),
    ),
)
