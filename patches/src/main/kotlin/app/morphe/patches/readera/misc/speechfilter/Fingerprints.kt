/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.readera.misc.speechfilter

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object SpeakTextFingerprint : Fingerprint(
    strings = listOf("SpeechHelper speek [%s]"),
    filters = listOf(
        methodCall(definingClass = "Landroid/speech/tts/TextToSpeech;", name = "speak"),
    ),
)

internal object SynthesizeTextFingerprint : Fingerprint(
    filters = listOf(
        methodCall(definingClass = "Landroid/speech/tts/TextToSpeech;", name = "synthesizeToFile"),
    ),
)
