/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.bookend

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

private const val SPEECH_SERVICE = "Lorg/readera/SpeechService;"

internal object BookEndPauseFingerprint : Fingerprint(
    definingClass = SPEECH_SERVICE,
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("SpeechService onSkipToNext track == null"),
        methodCall(opcode = Opcode.INVOKE_DIRECT, definingClass = SPEECH_SERVICE, returnType = "V"),
        methodCall(opcode = Opcode.INVOKE_VIRTUAL, parameters = listOf(), returnType = "V"),
    ),
)

internal object SessionStopFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("SpeechService onStop")),
)
