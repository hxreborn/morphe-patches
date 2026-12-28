/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.video.quality

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal const val VIDEO_PLAYER_CLASS = "Lcom/kick/mobile/playerv3/player/VideoPlayer;"
internal const val VIDEO_SIZE_CLASS = "Lcom/kick/mobile/playerv3/records/VideoSize;"
internal const val VIDEO_TRACK_CLASS = "Lcom/kick/mobile/playerv3/records/VideoTrack;"

internal object GetMaxResolutionFingerprint : Fingerprint(
    definingClass = VIDEO_PLAYER_CLASS,
    name = "getMaxResolution",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = VIDEO_SIZE_CLASS,
    parameters = emptyList(),
)

internal object SetMaxResolutionFingerprint : Fingerprint(
    definingClass = VIDEO_PLAYER_CLASS,
    name = "setMaxResolution",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(VIDEO_SIZE_CLASS),
)
