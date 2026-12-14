/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.chat.voice

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

private const val MMKV = "Lcom/tencent/mmkv/MMKV;"

private const val STRING = "Ljava/lang/String;"

private const val OBJECT = "Ljava/lang/Object;"

private const val CONTAINS_WINDOW = 2

private const val TYPED_READ_WINDOW = 6

private fun localTierRead(key: String, returnType: String, parameters: List<String>) = Fingerprint(
    returnType = returnType,
    parameters = parameters,
    filters = listOf(
        string("kv_settings_$key"),
        methodCall(
            definingClass = MMKV,
            name = "contains",
            parameters = listOf(STRING),
            returnType = "Z",
            location = MatchAfterWithin(CONTAINS_WINDOW),
        ),
        methodCall(
            definingClass = MMKV,
            parameters = listOf(STRING),
            returnType = "I",
            location = MatchAfterWithin(TYPED_READ_WINDOW),
        ),
    ),
)

internal val HoldToSpeakDelayFingerprint = localTierRead("input_view_voice_gesture_duration_ms", "I", emptyList())

internal val RecordingTailFingerprint = localTierRead("record_stop_delay_ms", "V", listOf("Z"))

internal val SilentMicrophoneTimeoutFingerprint =
    localTierRead("record_empty_detect_time_ms", OBJECT, listOf(OBJECT))

internal val VoiceBitrateFingerprint = localTierRead("opus_bitrate", OBJECT, listOf(OBJECT))
