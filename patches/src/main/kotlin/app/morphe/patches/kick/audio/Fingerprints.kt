/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.audio

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patches.kick.video.quality.VIDEO_PLAYER_CLASS
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

internal const val FOCUS_REQUEST_BUILDER_CLASS = "Landroid/media/AudioFocusRequest\$Builder;"
internal const val AUDIO_FOCUS_MANAGER_CLASS = "Lcom/kick/mobile/playerv3/managers/AudioFocusManager;"

internal object AudioFocusChangeFingerprint : Fingerprint(
    definingClass = AUDIO_FOCUS_MANAGER_CLASS,
    name = "onAudioFocusChange",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("I"),
)

internal object RequestAudioFocusFingerprint : Fingerprint(
    definingClass = AUDIO_FOCUS_MANAGER_CLASS,
    name = "requestAudioFocus",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(
            parameters = listOf(FOCUS_REQUEST_BUILDER_CLASS),
            returnType = "Landroid/media/AudioFocusRequest;",
            opcode = Opcode.INVOKE_STATIC,
        ),
    ),
)

internal object PlayingChangedFingerprint : Fingerprint(
    definingClass = AUDIO_FOCUS_MANAGER_CLASS,
    name = "onIsPlayingChanged",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(VIDEO_PLAYER_CLASS, "Z", "Ljava/lang/Boolean;"),
)
