/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.deepseek.chat.voice

import app.morphe.patches.deepseek.shared.localTierRead

private const val OBJECT = "Ljava/lang/Object;"

internal val HoldToSpeakDelayFingerprint = localTierRead("input_view_voice_gesture_duration_ms", "I", "I", emptyList())

internal val RecordingTailFingerprint = localTierRead("record_stop_delay_ms", "I", "V", listOf("Z"))

internal val SilentMicrophoneTimeoutFingerprint =
    localTierRead("record_empty_detect_time_ms", "I", OBJECT, listOf(OBJECT))

internal val VoiceBitrateFingerprint = localTierRead("opus_bitrate", "I", OBJECT, listOf(OBJECT))
