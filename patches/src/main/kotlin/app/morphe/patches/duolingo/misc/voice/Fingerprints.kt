/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.duolingo.misc.voice

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.InstructionLocation.MatchAfterAnywhere
import app.morphe.patcher.InstructionLocation.MatchAfterImmediately
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

private const val SESSION_TYPE_CLASS = "Lcom/duolingo/core/session/Session\$Type;"
internal const val STEP_BY_STEP_SESSION_TYPE_CLASS = "Lcom/duolingo/core/session/Session\$Type\$MathMultistepLesson;"
private const val EXO_PLAYER_INTERFACE = "Landroidx/media3/exoplayer/ExoPlayer;"
private const val MATH_PACKAGE = "Lcom/duolingo/feature/math"
private const val MATH_ELEMENT_FRAGMENT_CLASS = "$MATH_PACKAGE/challenge/MathElementFragment;"
private const val MATH_MULTI_STEP_FRAGMENT_CLASS = "$MATH_PACKAGE/multistep/MathBlobMultiStepFragment;"
private const val MATH_SUPPORT_SHEET_CLASS = "$MATH_PACKAGE/support/MathSupportBottomSheet;"
private const val TTS_FAILURE_REASON_CLASS = "Lcom/duolingo/core/audio/tts/TtsTracking\$FailureReason;"
private const val MATH_SPEECH_VOICE_WINDOW = 60
private const val MATH_HINT_VOICE_WINDOW = 20
private const val CHESS_VOICE_WINDOW = 24
private const val PLAYBACK_PARAMETERS_WINDOW = 8
private const val SESSION_TYPE_WINDOW = 4

private fun playVoiceCall(location: InstructionLocation = MatchAfterAnywhere()) = methodCall(
    opcode = Opcode.INVOKE_STATIC_RANGE,
    returnType = "V",
    parameters = listOf(
        "L",
        "Landroid/view/View;",
        "Z",
        "Ljava/lang/String;",
        "Lkotlin/jvm/functions/Function0;",
        "Lkotlin/jvm/functions/Function0;",
        "L",
        "L",
        "L",
        "F",
        "Ljava/lang/Integer;",
        "I",
    ),
    location = location,
)

internal object OpenExerciseFingerprint : Fingerprint(
    definingClass = "Lcom/duolingo/data/challenges/ElementFragment;",
    name = "onCreate",
    filters = listOf(
        string("sessionType"),
        checkCast(SESSION_TYPE_CLASS, location = MatchAfterWithin(SESSION_TYPE_WINDOW)),
    ),
)

internal object MathPromptVoiceFingerprint : Fingerprint(
    definingClass = MATH_ELEMENT_FRAGMENT_CLASS,
    filters = listOf(playVoiceCall()),
)

internal object MathSpeechVoiceFingerprint : Fingerprint(
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(definingClass = MATH_ELEMENT_FRAGMENT_CLASS, parameters = listOf(), returnType = "L"),
        playVoiceCall(MatchAfterWithin(MATH_SPEECH_VOICE_WINDOW)),
    ),
)

internal object MathStepVoiceFingerprint : Fingerprint(
    definingClass = MATH_MULTI_STEP_FRAGMENT_CLASS,
    filters = listOf(playVoiceCall()),
)

internal object MathHintVoiceFingerprint : Fingerprint(
    name = "emit",
    filters = listOf(
        fieldAccess(definingClass = MATH_SUPPORT_SHEET_CLASS, opcode = Opcode.IGET_OBJECT),
        playVoiceCall(MatchAfterWithin(MATH_HINT_VOICE_WINDOW)),
    ),
)

internal object ChessVoiceFingerprint : Fingerprint(
    name = "emit",
    filters = listOf(
        methodCall(definingClass = "Landroid/view/View;", name = "getVisibility"),
        playVoiceCall(MatchAfterWithin(CHESS_VOICE_WINDOW)),
    ),
)

internal object PlayVoiceUrlFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;", "L", "F", "Ljava/lang/Integer;", "Z"),
    filters = listOf(
        string("https"),
        fieldAccess(definingClass = TTS_FAILURE_REASON_CLASS, name = "EMPTY_URL"),
    ),
)

internal object PlayVoiceDataFingerprint : Fingerprint(
    classFingerprint = PlayVoiceUrlFingerprint,
    returnType = "V",
    parameters = listOf("L", "Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        fieldAccess(definingClass = TTS_FAILURE_REASON_CLASS, name = "EMPTY_URL"),
    ),
)

internal object SetVoiceSpeedFingerprint : Fingerprint(
    name = "invokeSuspend",
    filters = listOf(
        fieldAccess(type = EXO_PLAYER_INTERFACE, opcode = Opcode.IGET_OBJECT),
        checkCast("L", location = MatchAfterImmediately()),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            returnType = "V",
            parameters = listOf(),
            location = MatchAfterImmediately(),
        ),
        methodCall(
            opcode = Opcode.INVOKE_DIRECT,
            name = "<init>",
            parameters = listOf("F", "F"),
            location = MatchAfterWithin(PLAYBACK_PARAMETERS_WINDOW),
        ),
    ),
)

internal object SetPlayerVolumeFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("F"),
    interfaces = listOf(EXO_PLAYER_INTERFACE),
)
