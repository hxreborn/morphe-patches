/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.medal.download

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val CLIP_CLASS = "Ltv/medal/model/data/network/clips/Clip;"

private val socialVideoCall = methodCall(definingClass = CLIP_CLASS, name = "getSocialMediaVideo")

internal object DownloadClipFingerprint : Fingerprint(
    returnType = "L",
    strings = listOf("downloadClip requestedWatermark = "),
    filters = listOf(socialVideoCall),
)

internal object DownloadClipAndGetAppIntentFingerprint : Fingerprint(
    strings = listOf("downloadClipAndGetAppIntent withWatermark = "),
    filters = listOf(socialVideoCall),
)
