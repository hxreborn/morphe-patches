/*
 * Copyright © 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */
package app.morphe.patches.kick.audio

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.kick.misc.settings.markPatchApplied
import app.morphe.patches.kick.misc.settings.patchesSettingsPatch
import app.morphe.patches.kick.video.quality.VIDEO_PLAYER_CLASS
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.shared.misc.extension.kickKeepPlayingExtensionPatch
import app.morphe.patches.shared.misc.smali.replaceStub
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val STREAM_SOUND_CLASS = "Lapp/hxreborn/extension/kick/audio/StreamSound;"
private const val HOST_PLAYER_CLASS = "Lapp/hxreborn/extension/kick/audio/HostPlayer;"
private const val APP_CONTEXT_CLASS = "Lexpo/modules/kotlin/AppContext;"
internal const val EXO_PLAYER_CLASS = "Landroidx/media3/exoplayer/ExoPlayer;"
internal const val MEDIA_PLAYER_CLASS = "Landroidx/media3/common/Player;"

private fun connectHostPlayer() = mutableClassDefBy(HOST_PLAYER_CLASS).apply {
    mapOf("isMuted" to "getMuted", "isLive" to "isLive").forEach { (stub, getter) ->
        replaceStub(
            stub,
            1,
            """
                check-cast p0, $VIDEO_PLAYER_CLASS
                invoke-virtual { p0 }, $VIDEO_PLAYER_CLASS->$getter()Z
                move-result p0
                return p0
            """,
        )
    }
    replaceStub(
        "getPlayWhenReady",
        1,
        """
            check-cast p0, $VIDEO_PLAYER_CLASS
            invoke-virtual { p0 }, $VIDEO_PLAYER_CLASS->getPlayer()$EXO_PLAYER_CLASS
            move-result-object p0
            invoke-interface { p0 }, $MEDIA_PLAYER_CLASS->getPlayWhenReady()Z
            move-result p0
            return p0
        """,
    )
    replaceStub(
        "getVolume",
        1,
        """
            check-cast p0, $VIDEO_PLAYER_CLASS
            invoke-virtual { p0 }, $VIDEO_PLAYER_CLASS->getVolume()F
            move-result p0
            return p0
        """,
    )
    replaceStub(
        "setVolume",
        2,
        """
            check-cast p0, $VIDEO_PLAYER_CLASS
            invoke-virtual { p0, p1 }, $VIDEO_PLAYER_CLASS->setVolume(F)V
            return-void
        """,
    )
    listOf("play", "pause", "seekToDefaultPosition").forEach { command ->
        replaceStub(
            command,
            1,
            """
                check-cast p0, $VIDEO_PLAYER_CLASS
                invoke-virtual { p0 }, $VIDEO_PLAYER_CLASS->getPlayer()$EXO_PLAYER_CLASS
                move-result-object p0
                invoke-interface { p0 }, $MEDIA_PLAYER_CLASS->$command()V
                return-void
            """,
        )
    }
}

@Suppress("unused")
val keepPlayingPatch: Patch = patch(
    name = "Keep playing over other apps",
    description = "Keeps a stream playing when another app plays sound. Calls still pause it, " +
        "and it resumes after the call. " +
        "Disables over-the-air updates that would remove the change.",
) {
    compatibleWith(AppCompatibilities.KICK)
    dependsOn(patchesSettingsPatch, kickKeepPlayingExtensionPatch)

    execute {
        markPatchApplied("keepPlaying", keepPlayingPatch)
        connectHostPlayer()

        AudioFocusChangeFingerprint.method.apply {
            addInstructions(
                0,
                """
                    invoke-static { p1 }, $STREAM_SOUND_CLASS->handleFocusChange(I)Z
                    move-result t0
                    if-eqz t0, :stock
                    return-void
                """,
                ExternalLabel("stock", getInstruction(0)),
            )
        }

        RequestAudioFocusFingerprint.apply {
            val buildRequest = instructionMatches.single()
            val request = buildRequest.getInstruction<FiveRegisterInstruction>().registerC
            method.addInstructions(
                buildRequest.index,
                """
                    iget-object t0, p0, $AUDIO_FOCUS_MANAGER_CLASS->appContext:$APP_CONTEXT_CLASS
                    invoke-virtual { t0 }, $APP_CONTEXT_CLASS->getReactContext()Landroid/content/Context;
                    move-result-object t0
                    invoke-static { t0, v$request }, $STREAM_SOUND_CLASS->configureFocusRequest(Landroid/content/Context;$FOCUS_REQUEST_BUILDER_CLASS)V
                """,
            )
        }

        PlayingChangedFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p1 }, $VIDEO_PLAYER_CLASS->getContext()Landroid/content/Context;
                move-result-object t0
                invoke-static { t0, p1, p2 }, $STREAM_SOUND_CLASS->onPlayingChanged(Landroid/content/Context;Ljava/lang/Object;Z)V
            """,
        )
    }
}
